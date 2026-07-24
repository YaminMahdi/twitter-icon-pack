package com.mlab.twitter.icpack

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mlab.twitter.icpack.ui.theme.TwitterIconPackTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TwitterIconPackTheme {
                IconGallery()
            }
        }
    }
}

private data class PackIcon(val number: Int, val resourceId: Int) {
    val displayName: String get() = "Twitter ${number + 1}"
    val fileName: String get() = "twitter_icon_${number + 1}.png"
}

private val packIcons = listOf(
    R.drawable.ic_twitter0, R.drawable.ic_twitter1, R.drawable.ic_twitter2,
    R.drawable.ic_twitter3, R.drawable.ic_twitter4, R.drawable.ic_twitter5,
    R.drawable.ic_twitter6, R.drawable.ic_twitter7, R.drawable.ic_twitter8,
    R.drawable.ic_twitter9, R.drawable.ic_twitter10, R.drawable.ic_twitter11,
    R.drawable.ic_twitter12, R.drawable.ic_twitter13, R.drawable.ic_twitter14,
    R.drawable.ic_twitter15, R.drawable.ic_twitter16, R.drawable.ic_twitter17,
    R.drawable.ic_twitter18, R.drawable.ic_twitter19, R.drawable.ic_twitter20,
    R.drawable.ic_twitter21, R.drawable.ic_twitter22, R.drawable.ic_twitter23,
    R.drawable.ic_twitter24, R.drawable.ic_twitter25, R.drawable.ic_twitter26,
    R.drawable.ic_twitter27, R.drawable.ic_twitter28, R.drawable.ic_twitter29,
    R.drawable.ic_twitter30, R.drawable.ic_twitter31, R.drawable.ic_twitter32,
    R.drawable.ic_twitter33, R.drawable.ic_twitter34
).mapIndexed(::PackIcon)

@Composable
private fun IconGallery() {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingIconIndex by rememberSaveable { mutableIntStateOf(-1) }

    fun export(icon: PackIcon) {
        scope.launch {
            val result = withContext(Dispatchers.IO) { saveIcon(context, icon) }
            snackbarHostState.showSnackbar(result)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val icon = packIcons.getOrNull(pendingIconIndex)
        pendingIconIndex = -1
        if (granted && icon != null) {
            export(icon)
        } else {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.storage_permission_denied)) }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = stringResourceCompat(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResourceCompat(R.string.gallery_subtitle, packIcons.size),
                    modifier = Modifier.padding(top = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(152.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(packIcons, key = { it.resourceId }) { icon ->
                    IconCard(icon) {
                        if (
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                            context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            pendingIconIndex = icon.number
                            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        } else {
                            export(icon)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconCard(icon: PackIcon, onSave: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(icon.resourceId),
                    contentDescription = icon.displayName,
                    modifier = Modifier.size(88.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = icon.displayName,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge
                )
                Button(
                    onClick = onSave,
                    modifier = Modifier.semantics {
                        contentDescription = "Save ${icon.displayName} to Downloads"
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(stringResourceCompat(R.string.save))
                }
            }
        }
    }
}

@Composable
private fun stringResourceCompat(id: Int, vararg args: Any): String =
    androidx.compose.ui.res.stringResource(id, *args)

private fun saveIcon(context: Context, icon: PackIcon): String = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, icon.fileName)
            put(MediaStore.Downloads.MIME_TYPE, "image/png")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Twitter Icon Pack")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
        try {
            checkNotNull(resolver.openOutputStream(uri)).use { output ->
                context.resources.openRawResource(icon.resourceId).use { it.copyTo(output) }
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    } else {
        @Suppress("DEPRECATION")
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "Twitter Icon Pack"
        )
        check(directory.exists() || directory.mkdirs())
        FileOutputStream(File(directory, icon.fileName)).use { output ->
            context.resources.openRawResource(icon.resourceId).use { it.copyTo(output) }
        }
    }
    context.getString(R.string.saved_to_downloads, icon.fileName)
}.getOrElse {
    context.getString(R.string.save_failed)
}
