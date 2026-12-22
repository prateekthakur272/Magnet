package io.github.prateekthakur272.magnet.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.sharp.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.magnet.app.theme.MagnetThemeTokens
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadge
import io.github.prateekthakur272.magnet.app.ui.components.MagnetBadgeTone
import io.github.prateekthakur272.magnet.app.ui.components.MagnetCard
import io.github.prateekthakur272.magnet.app.ui.components.MagnetEmptyBlock
import io.github.prateekthakur272.magnet.app.ui.components.MagnetListRow
import io.github.prateekthakur272.magnet.app.ui.components.MagnetSheet
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTextField
import io.github.prateekthakur272.magnet.app.ui.components.MagnetTopBar

private data class OpenSourceLibrary(
    val name: String,
    val author: String,
    val version: String,
    val licenseName: String,
    val badgeTone: MagnetBadgeTone,
    val url: String,
    val licenseText: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenSourceLicensesScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MagnetThemeTokens.colors
    var query by remember { mutableStateOf("") }
    var selectedLibrary by remember { mutableStateOf<OpenSourceLibrary?>(null) }

    val filtered = remember(query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            MagnetOpenSourceLibraries
        } else {
            MagnetOpenSourceLibraries.filter { lib ->
                lib.name.contains(trimmed, ignoreCase = true) ||
                    lib.author.contains(trimmed, ignoreCase = true) ||
                    lib.licenseName.contains(trimmed, ignoreCase = true)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentColor = palette.inkPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            MagnetTopBar(
                title = "Open Source Licenses",
                subtitle = "${MagnetOpenSourceLibraries.size} third-party notices",
                onBackClick = onNavigateBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MagnetTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Filter libraries or license...",
                leadingIcon = Icons.Sharp.Search,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )

            if (filtered.isEmpty()) {
                MagnetEmptyBlock(
                    title = "No Matches",
                    message = "No open-source notices match \"$query\".",
                    icon = Icons.Sharp.Search,
                    stickerColor = palette.highlightAmber,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(items = filtered, key = { it.name }) { library ->
                        MagnetListRow(
                            title = library.name,
                            subtitle = "${library.author} · v${library.version}",
                            onClick = { selectedLibrary = library },
                            trailing = {
                                MagnetBadge(
                                    label = library.licenseName,
                                    tone = library.badgeTone,
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    selectedLibrary?.let { library ->
        MagnetSheet(
            title = library.name,
            onDismissRequest = { selectedLibrary = null },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${library.author} · v${library.version}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                    )
                    MagnetBadge(
                        label = library.licenseName,
                        tone = library.badgeTone,
                    )
                }

                Text(
                    text = library.url,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary,
                )

                MagnetCard(
                    containerColor = palette.surfaceRecessed,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Text(
                        text = library.licenseText.trimIndent(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkPrimary,
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private const val APACHE_2_0_TEXT = """
    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
"""

private const val MIT_LICENSE_TEXT = """
    Permission is hereby granted, free of charge, to any person obtaining a copy
    of this software and associated documentation files (the "Software"), to deal
    in the Software without restriction, including without limitation the rights
    to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
    copies of the Software, and to permit persons to whom the Software is
    furnished to do so, subject to the following conditions:

    The above copyright notice and this permission notice shall be included in all
    copies or substantial portions of the Software.

    THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
    IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
    FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
    AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
    LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
    OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
    SOFTWARE.
"""

private const val BSD_3_CLAUSE_TEXT = """
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are met:

    1. Redistributions of source code must retain the above copyright notice,
       this list of conditions and the following disclaimer.
    2. Redistributions in binary form must reproduce the above copyright notice,
       this list of conditions and the following disclaimer in the documentation
       and/or other materials provided with the distribution.
    3. Neither the name of the copyright holder nor the names of its contributors
       may be used to endorse or promote products derived from this software
       without specific prior written permission.

    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
    AND ANY EXPRESS OR IMPLIED WARRANTIES ARE DISCLAIMED.
"""

private const val GPL_3_TEXT = """
    This program is free software: you can redistribute it and/or modify it
    under the terms of the GNU General Public License as published by the Free
    Software Foundation, either version 3 of the License, or (at your option)
    any later version.

    This program is distributed in the hope that it will be useful, but WITHOUT
    ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
    FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
    more details.

        https://www.gnu.org/licenses/gpl-3.0.html
"""

private val MagnetOpenSourceLibraries = listOf(
    OpenSourceLibrary(
        name = "AndroidX Activity Compose",
        author = "The Android Open Source Project",
        version = "1.13.1",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/jetpack/androidx/releases/activity",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "AndroidX Core KTX",
        author = "The Android Open Source Project",
        version = "1.20.0",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/jetpack/androidx/releases/core",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "AndroidX DataStore",
        author = "The Android Open Source Project",
        version = "1.3.0",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/jetpack/androidx/releases/datastore",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "AndroidX Lifecycle",
        author = "The Android Open Source Project",
        version = "2.11.1",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/jetpack/androidx/releases/lifecycle",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "AndroidX Navigation Compose",
        author = "The Android Open Source Project",
        version = "2.10.2",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/jetpack/androidx/releases/navigation",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "AndroidX Room",
        author = "The Android Open Source Project",
        version = "2.8.5",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/jetpack/androidx/releases/room",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "AndroidX WorkManager",
        author = "The Android Open Source Project",
        version = "2.12.0",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/jetpack/androidx/releases/work",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "Dagger Hilt",
        author = "Google LLC",
        version = "2.59.2",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://dagger.dev/hilt/",
        licenseText = "Copyright (C) The Dagger Authors\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "Jetpack Compose & Material 3",
        author = "The Android Open Source Project",
        version = "2026.02.01",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://developer.android.com/compose",
        licenseText = "Copyright (C) The Android Open Source Project\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "Kotlin Coroutines",
        author = "JetBrains s.r.o.",
        version = "1.10.2",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://github.com/Kotlin/kotlinx.coroutines",
        licenseText = "Copyright 2000-2025 JetBrains s.r.o. and Kotlin Programming Language contributors.\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "Kotlinx Serialization",
        author = "JetBrains s.r.o.",
        version = "1.8.1",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://github.com/Kotlin/kotlinx.serialization",
        licenseText = "Copyright 2017-2025 JetBrains s.r.o. and Kotlin Programming Language contributors.\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "libtorrent (Rasterbar)",
        author = "Arvid Norberg",
        version = "2.0.x",
        licenseName = "BSD-3",
        badgeTone = MagnetBadgeTone.Blue,
        url = "https://www.libtorrent.org/",
        licenseText = "Copyright (c) 2003-2025, Arvid Norberg\n\n$BSD_3_CLAUSE_TEXT",
    ),
    OpenSourceLibrary(
        name = "libtorrent4j",
        author = "libtorrent4j contributors",
        version = "2.1.0-35",
        licenseName = "MIT",
        badgeTone = MagnetBadgeTone.Green,
        url = "https://github.com/aldenml/libtorrent4j",
        licenseText = "Copyright (c) 2018-2025, aldenml\n\n$MIT_LICENSE_TEXT",
    ),
    OpenSourceLibrary(
        name = "OkHttp",
        author = "Square, Inc.",
        version = "4.12.0",
        licenseName = "APACHE 2.0",
        badgeTone = MagnetBadgeTone.Neutral,
        url = "https://square.github.io/okhttp/",
        licenseText = "Copyright 2019 Square, Inc.\n\n$APACHE_2_0_TEXT",
    ),
    OpenSourceLibrary(
        name = "youtubedl-android",
        author = "junkfood02 & yausername",
        version = "0.18.1",
        licenseName = "GPL-3.0",
        badgeTone = MagnetBadgeTone.Amber,
        url = "https://github.com/yausername/youtubedl-android",
        licenseText = "Copyright (C) youtubedl-android contributors\n\n$GPL_3_TEXT",
    ),
).sortedBy { it.name.lowercase() }
