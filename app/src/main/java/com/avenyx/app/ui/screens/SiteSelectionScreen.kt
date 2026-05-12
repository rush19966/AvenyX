package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class Site(
    val id: String = "",
    val name: String = "",
    val address: String = ""
)

@Composable
fun SiteSelectionScreen(
    onBack: () -> Unit,
    onSiteSelected: (Site) -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    val userId = auth.currentUser?.uid ?: ""

    var sites by remember {
        mutableStateOf(listOf<Site>())
    }

    var recentSites by remember {
        mutableStateOf(listOf<Site>())
    }

    var favoriteIds by remember {
        mutableStateOf(setOf<String>())
    }

    var search by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        // All sites
        firestore.collection("sites")
            .get()
            .addOnSuccessListener { result ->

                sites = result.documents.map {

                    Site(
                        id = it.id,
                        name = it.getString("name") ?: "",
                        address = it.getString("address") ?: ""
                    )

                }.sortedBy { it.name }
            }

        // Recent sites
        firestore.collection("user_recent_sites")
            .document(userId)
            .collection("sites")
            .get()
            .addOnSuccessListener { result ->

                recentSites = result.documents.map {

                    Site(
                        id = it.getString("siteId") ?: "",
                        name = it.getString("name") ?: "",
                        address = it.getString("address") ?: ""
                    )
                }.distinctBy { it.id }
            }

        // Favorite sites
        firestore.collection("user_favorite_sites")
            .document(userId)
            .collection("sites")
            .get()
            .addOnSuccessListener { result ->

                favoriteIds =
                    result.documents.map { it.id }.toSet()
            }
    }

    val filteredSites = sites.filter {

        it.name.contains(search, true) ||
                it.address.contains(search, true)
    }

    val favoriteSites = filteredSites.filter {
        favoriteIds.contains(it.id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
    MaterialTheme.colorScheme.background
)
    ) {

        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(
                    dashboardGradient()
                )
        ) {

            IconButton(
                onClick = onBack,
                modifier = Modifier.padding(12.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {

                Text(
                    text = "Select Site",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )

                Text(
                    text = "Choose your work location",
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search
        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = {
                Text("Search site...")
            },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {

            // Favorites
            if (favoriteSites.isNotEmpty()) {

                item {

                    Text(
                        text = "⭐ Favorites",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(favoriteSites) { site ->

                    SiteCard(
                        site = site,
                        isFavorite = true,
                        onFavoriteClick = {

                            firestore.collection("user_favorite_sites")
                                .document(userId)
                                .collection("sites")
                                .document(site.id)
                                .delete()

                            favoriteIds =
                                favoriteIds - site.id
                        },
                        onClick = {
                            onSiteSelected(site)
                        }
                    )
                }
            }

            // Recent sites
            if (recentSites.isNotEmpty()) {

                item {

                    Text(
                        text = "🕓 Recent Sites",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(recentSites) { site ->

                    SiteCard(
                        site = site,
                        isFavorite = favoriteIds.contains(site.id),
                        onFavoriteClick = {

                            if (favoriteIds.contains(site.id)) {

                                firestore.collection("user_favorite_sites")
                                    .document(userId)
                                    .collection("sites")
                                    .document(site.id)
                                    .delete()

                                favoriteIds =
                                    favoriteIds - site.id

                            } else {

                                firestore.collection("user_favorite_sites")
                                    .document(userId)
                                    .collection("sites")
                                    .document(site.id)
                                    .set(mapOf("saved" to true))

                                favoriteIds =
                                    favoriteIds + site.id
                            }
                        },
                        onClick = {
                            onSiteSelected(site)
                        }
                    )
                }
            }

            // All sites
            item {

                Text(
                    text = "🏢 All Sites",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(filteredSites) { site ->

                SiteCard(
                    site = site,
                    isFavorite = favoriteIds.contains(site.id),
                    onFavoriteClick = {

                        if (favoriteIds.contains(site.id)) {

                            firestore.collection("user_favorite_sites")
                                .document(userId)
                                .collection("sites")
                                .document(site.id)
                                .delete()

                            favoriteIds =
                                favoriteIds - site.id

                        } else {

                            firestore.collection("user_favorite_sites")
                                .document(userId)
                                .collection("sites")
                                .document(site.id)
                                .set(mapOf("saved" to true))

                            favoriteIds =
                                favoriteIds + site.id
                        }
                    },
                    onClick = {
                        onSiteSelected(site)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SiteCard(
    site: Site,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = Color(0xFF00C6A7)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = site.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = site.address,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(
                onClick = onFavoriteClick
            ) {

                Icon(
                    if (isFavorite)
                        Icons.Default.Star
                    else
                        Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = Color(0xFFFFB300)
                )
            }
        }
    }
}