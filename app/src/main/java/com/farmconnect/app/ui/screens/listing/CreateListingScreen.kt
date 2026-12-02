package com.farmconnect.app.ui.screens.listing

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.QualityGrade
import com.farmconnect.app.data.model.QuantityUnit
import com.farmconnect.app.ui.components.FarmConnectPrimaryButton
import com.farmconnect.app.ui.components.FarmConnectTextField
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.viewmodel.CreateListingViewModel

import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.farmconnect.app.utils.LocationHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingScreen(
    viewModel: CreateListingViewModel,
    onBackClick: () -> Unit,
    onListingCreated: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    var isDetectingLocation by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEach { viewModel.addImage(it) }
    }

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        photoPickerLauncher.launch("image/*")
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions.values.any { it }
        if (isGranted) {
            scope.launch {
                isDetectingLocation = true
                val loc = LocationHelper.getCurrentLocation(context)
                if (loc.state.isNotBlank()) viewModel.updateState(loc.state)
                if (loc.district.isNotBlank()) viewModel.updateDistrict(loc.district)
                if (loc.villageOrTown.isNotBlank()) viewModel.updateVillageOrTown(loc.villageOrTown)
                isDetectingLocation = false
            }
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        val newId = uiState.createdProductId
        if (uiState.isSuccess && !newId.isNullOrBlank()) {
            viewModel.resetState()
            onListingCreated(newId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Publish Crop Listing", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.resetState()
                            onBackClick()
                        }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            Text(text = "Crop Photos (Cloudinary Upload)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedCard(
                        onClick = {
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                mediaPermissionLauncher.launch(
                                    arrayOf(
                                        android.Manifest.permission.READ_MEDIA_IMAGES,
                                        android.Manifest.permission.CAMERA
                                    )
                                )
                            } else {
                                mediaPermissionLauncher.launch(
                                    arrayOf(
                                        android.Manifest.permission.READ_EXTERNAL_STORAGE,
                                        android.Manifest.permission.CAMERA
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        colors = CardDefaults.outlinedCardColors(containerColor = ForestGreenPrimary.copy(alpha = 0.05f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = "Add Photos", tint = ForestGreenPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Add Photo", style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary)
                        }
                    }
                }
                items(uiState.selectedImages) { uri ->
                    Box(modifier = Modifier.size(90.dp)) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Selected Crop Image",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(22.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                .clickable { viewModel.removeImage(uri) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Product Identity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            FarmConnectTextField(
                value = uiState.name,
                onValueChange = { viewModel.updateName(it) },
                label = "Crop / Product Name*",
                placeholder = "e.g. Fresh Organic Tomatoes"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = "Select Category*", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(Category.entries) { cat ->
                    FilterChip(
                        selected = uiState.category == cat,
                        onClick = { viewModel.updateCategory(cat) },
                        label = { Text(cat.displayName) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FarmConnectTextField(
                value = uiState.variety,
                onValueChange = { viewModel.updateVariety(it) },
                label = "Crop Variety / Subtype",
                placeholder = "e.g. Hybrid Red, Sharbati Gold"
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Quantity & Pricing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row {
                FarmConnectTextField(
                    value = uiState.availableQuantity,
                    onValueChange = { viewModel.updateAvailableQuantity(it) },
                    label = "Available Quantity*",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Unit*", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(QuantityUnit.entries) { u ->
                            FilterChip(
                                selected = uiState.quantityUnit == u,
                                onClick = { viewModel.updateQuantityUnit(u) },
                                label = { Text(u.shortName) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FarmConnectTextField(
                value = uiState.pricePerUnit,
                onValueChange = { viewModel.updatePricePerUnit(it) },
                label = "Price per Unit (₹)*",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Price Negotiable", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(text = "Allow buyers to submit counter-offers", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(
                        checked = uiState.isNegotiable,
                        onCheckedChange = { viewModel.updateIsNegotiable(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Quality & Classification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                QualityGrade.entries.forEach { qg ->
                    FilterChip(
                        selected = uiState.qualityGrade == qg,
                        onClick = { viewModel.updateQualityGrade(qg) },
                        label = { Text(qg.displayName) },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Organic Crop", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(text = "Grown without synthetic pesticides", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(
                        checked = uiState.isOrganic,
                        onCheckedChange = { viewModel.updateIsOrganic(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Crop / Produce Location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isDetectingLocation) "Detecting..." else "📍 Auto-Detect Location",
                        color = ForestGreenPrimary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                FarmConnectTextField(
                    value = uiState.state,
                    onValueChange = { viewModel.updateState(it) },
                    label = "State*",
                    placeholder = "e.g. Maharashtra",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FarmConnectTextField(
                    value = uiState.district,
                    onValueChange = { viewModel.updateDistrict(it) },
                    label = "District / City*",
                    placeholder = "e.g. Nashik",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            FarmConnectTextField(
                value = uiState.villageOrTown,
                onValueChange = { viewModel.updateVillageOrTown(it) },
                label = "Village / Town / Mandi Area",
                placeholder = "e.g. Pimpalgaon"
            )

            Spacer(modifier = Modifier.height(16.dp))

            FarmConnectTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDescription(it) },
                label = "Description & Packing Info",
                placeholder = "Describe crop freshness, packing condition, delivery details...",
                singleLine = false
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            FarmConnectPrimaryButton(
                text = "Publish Listing",
                onClick = { viewModel.publishListing() },
                isLoading = uiState.isLoading
            )
        }
    }
}
