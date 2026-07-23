package com.example.mcfamily.presentation.screens.resources

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.domain.model.Resource
import com.example.mcfamily.domain.model.ResourceCategory
import com.example.mcfamily.presentation.components.*
import com.example.mcfamily.presentation.theme.*

@Composable
fun ResourcesScreen(
    onBack: () -> Unit,
    viewModel: ResourcesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        // ── Header verde ──
        GradientHeader(
            startColor = ResourcesGradientStart,
            endColor = ResourcesGradientEnd,
            onBack = onBack
        ) {
            Text(
                "Recursos",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Información y apoyo",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Search bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearch,
                placeholder = { Text("Buscar recursos...", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                singleLine = true
            )
        }

        // ── Category chips ──
        LazyRow(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(ResourceCategory.entries) { category ->
                McChip(
                    text = category.label,
                    isSelected = state.selectedCategory == category,
                    onClick = { viewModel.selectCategory(category) }
                )
            }
        }

        // ── Resource list ──
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.resources.forEach { resource ->
                ResourceCard(resource = resource)
            }

            if (state.resources.isEmpty() && !state.isLoading) {
                EmptyState(
                    icon = Icons.Default.MenuBook,
                    message = "No se encontraron recursos."
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ResourceCard(resource: Resource) {
    val (iconVector, iconColor) = when (resource.iconType) {
        "health" -> Pair(Icons.Default.MedicalServices, SuccessGreen)
        "heart" -> Pair(Icons.Default.Favorite, MemoryGradientStart)
        "money" -> Pair(Icons.Default.AttachMoney, WarningAmber)
        else -> Pair(Icons.Default.Info, InfoBlue)
    }

    McCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconVector, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(resource.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(resource.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Leer más →",
                    style = MaterialTheme.typography.labelLarge,
                    color = iconColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
