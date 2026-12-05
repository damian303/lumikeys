package com.dhobson.lumi.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhobson.lumi.Component
import com.dhobson.lumi.Licences
import com.dhobson.lumi.R

/** The app's version, the keyboard disclaimer, and the notices for everything built into it. */
@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    var open by rememberSaveable { mutableStateOf<String?>(null) } // name of the component showing its licence

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("About ${stringResource(R.string.app_name)}") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text("Version $version", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Works with ROLI LUMI Keys and ROLI Piano M keyboards. Not affiliated with or endorsed by ROLI. " +
                        "LUMI and ROLI are trademarks of their owners.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text("Built with", style = MaterialTheme.typography.titleMedium)
                Text("Tap one to read its licence.", style = MaterialTheme.typography.bodySmall)
                Licences.components.forEach { component ->
                    ComponentCard(
                        component,
                        expanded = open == component.name,
                        onClick = { open = if (open == component.name) null else component.name },
                    )
                }
            }
        },
    )
}

@Composable
private fun ComponentCard(component: Component, expanded: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val title = if (component.version.isEmpty()) component.name else "${component.name} ${component.version}"
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(component.use, style = MaterialTheme.typography.bodySmall)
            Text(component.copyright, style = MaterialTheme.typography.bodySmall)
            Text("${component.licence}. Source: ${component.sourceUrl}", style = MaterialTheme.typography.bodySmall)
            if (expanded) {
                val text = remember(component.licenceFile) {
                    runCatching {
                        context.assets.open("${Licences.FOLDER}/${component.licenceFile}").bufferedReader().use { it.readText() }
                    }.getOrElse { "The licence text could not be read." }
                }
                Text(text, fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
    }
}
