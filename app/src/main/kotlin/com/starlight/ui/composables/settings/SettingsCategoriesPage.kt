package com.starlight.ui.composables.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun SettingsCategoriesPage(
    lastSelectedCategory: SettingsCategory,
    onSelectCategory: (SettingsCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val focusRequesters = remember {
        SettingsCategory.entries.associateWith { FocusRequester() }
    }

    LaunchedEffect(Unit) {
        val targetIndex = lastSelectedCategory.ordinal
        if (targetIndex > 0) {
            listState.scrollToItem(targetIndex)
        }
        try {
            focusRequesters[lastSelectedCategory]?.requestFocus()
        } catch (_: Exception) {
            // Focus requester may not be attached if transitioned away quickly
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(
            items = SettingsCategory.entries,
            key = { it.name },
        ) { category ->
            SettingsActionItem(
                title = stringResource(category.titleRes),
                summary = stringResource(category.summaryRes),
                showChevron = true,
                leadingContent = {
                    Image(
                        painter = painterResource(category.iconRes),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color(0xFF25B9EF)),
                        modifier = Modifier.size(22.dp),
                    )
                },
                onClick = { onSelectCategory(category) },
                modifier = Modifier.focusRequester(focusRequesters.getValue(category)),
            )
        }
    }
}
