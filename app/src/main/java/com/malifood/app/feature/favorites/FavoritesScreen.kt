package com.malifood.app.feature.favorites

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.malifood.app.R
import com.malifood.app.core.components.EmptyState
import com.malifood.app.core.theme.MaliFoodTheme

@Composable
fun FavoritesScreen(modifier: Modifier = Modifier) {
    EmptyState(
        message = stringResource(R.string.empty_favorites),
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenPreview() {
    MaliFoodTheme {
        FavoritesScreen()
    }
}
