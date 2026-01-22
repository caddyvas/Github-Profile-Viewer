package com.deepak.githubprofileviewer.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.deepak.githubprofileviewer.data.remote.GithubApiService
import com.deepak.githubprofileviewer.data.remote.GithubRepoDto
import com.deepak.githubprofileviewer.data.remote.GithubUserDto
import com.deepak.githubprofileviewer.data.repository.GithubRepositoryImpl
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo
import com.deepak.githubprofileviewer.ui.theme.GithubProfileViewerTheme
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    //make it one time access, declare it lazy
    private val githubApiService: GithubApiService by lazy {
        val loggingInterceptor =
            HttpLoggingInterceptor().apply { // adding interceptor to view network logs
                level = HttpLoggingInterceptor.Level.BODY
            }
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GithubApiService::class.java)
    }

    // Let the ViewModelProvider create the ViewModel
    private val githubViewModel: GithubViewModel by viewModels {
        GithubViewModelFactory(GithubRepositoryImpl(githubApiService))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GithubProfileViewerTheme {
                GithubInfoScreen(githubViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GithubInfoScreen(viewModel: GithubViewModel) {
    var searchText by remember { mutableStateOf("") }
    val uiState = viewModel.uiState

    Scaffold(topBar = {
        TopAppBar(
            title = {
                Text(
                    "Github Profile Viewer",
                    color = Color.White
                )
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
            // Search Bar
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Enter a Github user id") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Spacer(modifier = Modifier.padding(8.dp))

                OutlinedButton(
                    onClick = { viewModel.searchUser(searchText) },
                    colors = ButtonDefaults.buttonColors(
                        contentColor = Color(0xFF0D47A1),
                        containerColor = Color(0xFF90CAF9)
                    ),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(
                        1.dp,
                        Color(0xFF546E7A)
                    ),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(
                        "SEARCH",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.padding(16.dp))

            // Customize on how Compose should react to state.
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else if (uiState.userInfo != null) {
                UserInfoView(
                    uiState.userInfo,
                    uiState.repos
                ) // Show user Github info only when state is not null.
            }
        }
    }
}

@Composable
fun UserInfoView(userInfo: UserInfo, repos: List<RepoDetails>) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        AsyncImage(
            model = userInfo.avatarUrl,
            contentDescription = "Avatar_Image",
            modifier = Modifier
                .size(120.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = userInfo.name,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(repos) { repoDetail ->
                RepositoryItem(repoDetail, onClick = { /* TODO */ })
            }
        }
    }
}


/**
 * UI row Component for rendering an individual repository item in the lazy column.
 * List item within the lazy column to display repository info.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositoryItem(repoDetail: RepoDetails, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = repoDetail.name,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = repoDetail.description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewOfGithubInfoSearchScreen() {
    // create a fake implementation of the GithubApiService to make Preview work.
    val fakeApiService = object : GithubApiService {
        override suspend fun getUser(userId: String): GithubUserDto {
            // This dummy data will not be shown as the ViewModel's initial state is empty
            return GithubUserDto("Test User", "")
        }

        override suspend fun getUserRepos(userId: String): List<GithubRepoDto> {
            return emptyList()
        }
    }

    // render the initial state of the screen.
    GithubInfoScreen(
        GithubViewModel(
            GithubRepositoryImpl(fakeApiService)
        )
    )
}
