package com.farmconnect.app.ui.screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.QualityGrade
import com.farmconnect.app.ui.components.EmptyStateView
import com.farmconnect.app.ui.components.FullScreenLoading
import com.farmconnect.app.ui.components.ProductCard
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.viewmodel.ExploreViewModel

@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    onProductClick: (Product) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showFilters by remember { mutableStateOf(false) }

    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Text(
                    text = "Explore Marketplace",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Search crops, variety, location...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { showFilters = !showFilters },
                        modifier = Modifier.background(ForestGreenPrimary.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = ForestGreenPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Category Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { viewModel.onCategorySelected(null) },
                            label = { Text("All") }
                        )
                    }
                    items(Category.entries) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = { viewModel.onCategorySelected(cat) },
                            label = { Text(cat.displayName) }
                        )
                    }
                }

                if (showFilters) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp)
                    ) {
                        Text(text = "Quality Grade", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(QualityGrade.entries) { qg ->
                                FilterChip(
                                    selected = uiState.selectedQuality == qg,
                                    onClick = { viewModel.onQualitySelected(qg) },
                                    label = { Text(qg.displayName) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row {
                            FilterChip(
                                selected = uiState.organicOnly,
                                onClick = { viewModel.toggleOrganic(!uiState.organicOnly) },
                                label = { Text("Organic Only") },
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            FilterChip(
                                selected = uiState.negotiableOnly,
                                onClick = { viewModel.toggleNegotiable(!uiState.negotiableOnly) },
                                label = { Text("Negotiable Price") }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Results (${uiState.products.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (uiState.products.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                EmptyStateView(
                    title = "No Listings Found",
                    description = "Try adjusting your search query or clear active filters.",
                    actionButtonText = "Clear Filters",
                    onActionClick = { viewModel.clearFilters() }
                )
            }
        } else {
            items(uiState.products) { product ->
                ProductCard(
                    product = product,
                    onProductClick = onProductClick,
                    onFavouriteToggle = { viewModel.toggleFavourite(it) },
                    isFavourite = product.id in uiState.favouriteProductIds
                )
            }
        }
    }
}
