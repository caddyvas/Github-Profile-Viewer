package com.deepak.githubprofileviewer.ui

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.deepak.githubprofileviewer.R
import com.deepak.githubprofileviewer.data.remote.GithubApiService
import com.deepak.githubprofileviewer.data.repository.GithubRepositoryImpl
import com.deepak.githubprofileviewer.model.RepoDetails
import com.deepak.githubprofileviewer.model.UserInfo
import com.deepak.githubprofileviewer.ui.navigation.ScreenRoutes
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
        GithubViewModelFactory(GithubRepositoryImpl(githubApiService), application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GithubProfileViewerTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = ScreenRoutes.Profile.route
                ) {
                    composable(ScreenRoutes.Profile.route) {
                        GithubInfoScreen(
                            uiState = githubViewModel.uiState,
                            onSearch = { githubViewModel.searchUser(it) },
                            onRepoClick = { repoName ->
                                navController.navigate(ScreenRoutes.RepoDetail.createRoute(repoName))
                            }
                        )
                    }
                    // get things ready for RepoDetailsScreen. Modern way of doing intent.getExtra(), intent.putExtra()
                    composable(ScreenRoutes.RepoDetail.route) { backStackEntry ->
                        val repoName = backStackEntry.arguments?.getString("repoName")
                        val repo = githubViewModel.uiState.repos.find { it.name == repoName }
                        if (repo != null) {
                            RepoDetailScreen(
                                repo = repo,
                                totalForks = githubViewModel.uiState.totalForksCount,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GithubInfoScreen(
    uiState: GithubUiState,
    onSearch: (String) -> Unit,
    onRepoClick: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Scaffold(topBar = {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(id = R.string.app_title),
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
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus() // dismiss on tap outside
                    })
                }
        ) {
            // Search Bar
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text(stringResource(id = R.string.search_placeholder)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("SearchTextField"), // testTag for UI testing purpose
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        unfocusedPlaceholderColor = Color.Gray,
                        focusedPlaceholderColor = Color.Gray
                    ),
                    // Keyboard validations
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchText.isNotEmpty()) {
                                onSearch(searchText)
                                focusManager.clearFocus()
                            }
                        }
                    )
                )

                Spacer(modifier = Modifier.padding(8.dp))

                OutlinedButton(
                    onClick = {
                        onSearch(searchText)
                        focusManager.clearFocus()
                    },
                    enabled = searchText.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = Color(0xFF0D47A1),
                        containerColor = Color(0xFF90CAF9),
                        disabledContentColor = Color.DarkGray,
                        disabledContainerColor = Color.LightGray
                    ),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(
                        1.dp,
                        Color(0xFF546E7A)
                    ),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.search_button_text),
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
                    userInfo = uiState.userInfo,
                    repos = uiState.repos,
                    onRepoClick = onRepoClick
                ) // Show user Github info only when state is not null.
            }
        }
    }
}

@Composable
fun UserInfoView(
    userInfo: UserInfo,
    repos: List<RepoDetails>,
    onRepoClick: (String) -> Unit
) {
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
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(repos) { repoDetail ->
                RepositoryItem(repoDetail, onClick = { onRepoClick(repoDetail.name) })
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
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = Color.Black
        )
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
    val fakeUiState = GithubUiState(
        userInfo = UserInfo(
            name = "Test User",
            avatarUrl = ""
        ),
        repos = listOf(
            RepoDetails("Repo 1", "Description 1", "", 0, 0, "", 0, 0),
            RepoDetails("Repo 2", "Description 2", "", 0, 0, "", 0, 0)
        )
    )
    GithubProfileViewerTheme {
        GithubInfoScreen(uiState = fakeUiState, onSearch = {}, onRepoClick = {})
    }
}
