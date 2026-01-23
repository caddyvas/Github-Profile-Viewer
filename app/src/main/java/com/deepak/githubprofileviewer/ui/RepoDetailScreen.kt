package com.deepak.githubprofileviewer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepak.githubprofileviewer.R
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.ui.theme.GithubProfileViewerTheme

private const val FORKS_THRESHOLD = 5000

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepoDetailScreen(repo: RepoDetails, totalForks: Int, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(repo.name, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3F51B5)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFD4E2EE))
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = repo.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = stringResource(id = R.string.language_label, repo.language), style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = stringResource(id = R.string.stars_label, repo.stars), style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = stringResource(id = R.string.watchers_label, repo.watchersCount), style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = stringResource(id = R.string.open_issues_label, repo.openIssuesCount), style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = repo.updatedAt, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))

            val starBadgeColor = if (totalForks > FORKS_THRESHOLD) Color(0xFFDC1D34) else Color.Black
            Text(
                text = stringResource(id = R.string.total_forks_label, totalForks),
                style = MaterialTheme.typography.titleMedium,
                color = starBadgeColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewOfRepoDetailScreen() {
    val repo = RepoDetails(
        "My Great Repo",
        "This is a test description.",
        "Updated on Jan 1, 2026",
        123,
        45,
        "Kotlin",
        67,
        8
    )
    GithubProfileViewerTheme {
        RepoDetailScreen(repo = repo, totalForks = 5001, onBack = {})
    }
}
