package com.example.lab09

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun ScreenPosts(navController: NavHostController, servicio: PostApiService) {
    var listaPosts: SnapshotStateList<PostModel> = remember { mutableStateListOf() }

    // Ejecuta la llamada a la API solo una vez cuando la pantalla se carga
    LaunchedEffect(Unit) {
        try {
            val listado = servicio.getUserPosts()
            listaPosts.addAll(listado)
        } catch (e: Exception) {
            Log.e("API_CALL", "Error al obtener los posts: ${e.message}")
        }
    }

    LazyColumn {
        items(listaPosts) { item ->
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Text(text = item.id.toString(), modifier = Modifier.weight(0.1f))
                Spacer(Modifier.width(8.dp))
                Text(text = item.title, modifier = Modifier.weight(0.8f))
                IconButton(
                    onClick = {
                        navController.navigate("postsVer/${item.id}")
                        Log.e("POSTS", "ID = ${item.id}")
                    },
                    modifier = Modifier.weight(0.1f)
                ) {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = "Ver")
                }
            }
            Divider()
        }
    }
}

@Composable
fun ScreenPost(navController: NavHostController, servicio: PostApiService, id: Int) {
    var post by remember { mutableStateOf<PostModel?>(null) }

    LaunchedEffect(Unit) {
        try {
            val xpost = servicio.getUserPostById(id)
            post = xpost
        } catch (e: Exception) {
            Log.e("API_CALL", "Error al obtener el post por ID: ${e.message}")
        }
    }

    Column(
        Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        if (post != null) {
            OutlinedTextField(value = post!!.id.toString(), onValueChange = {}, label = { Text("ID") }, readOnly = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = post!!.userId.toString(), onValueChange = {}, label = { Text("User ID") }, readOnly = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = post!!.title, onValueChange = {}, label = { Text("Title") }, readOnly = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = post!!.body, onValueChange = {}, label = { Text("Body") }, readOnly = true, modifier = Modifier.fillMaxWidth(), maxLines = 5)
        } else {
            // Muestra un indicador de carga mientras los datos se obtienen
            CircularProgressIndicator()
        }
    }
}