package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.di.AppContainer
import com.example.ui.about.AboutScreen
import com.example.ui.feed.FeedScreen
import com.example.ui.feed.FeedViewModel
import com.example.ui.jobs.JobDetailScreen
import com.example.ui.jobs.JobDetailViewModel
import com.example.ui.jobs.JobsScreen
import com.example.ui.jobs.JobsViewModel
import com.example.ui.media.MediaViewerScreen
import com.example.ui.mentor.MentorDetailScreen
import com.example.ui.mentor.MentorDetailViewModel
import com.example.ui.mentors.MentorsScreen
import com.example.ui.mentors.MentorsViewModel
import com.example.ui.post.PostDetailScreen
import com.example.ui.post.PostDetailViewModel
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.PublicUserScreen
import com.example.ui.profile.UserProfileViewModel
import com.example.ui.pulse.PulseReelsScreen
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgCanvas
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgSurfaceNav
import com.example.ui.theme.GfgTextMuted

object GfgRoutes {
    const val PULSE = "pulse"
    const val FEED = "feed"
    const val JOBS = "jobs"
    const val MENTORS = "mentors"
    const val PROFILE = "profile"
    const val ABOUT = "about"
    const val MEDIA_VIEWER = "media_viewer"
    const val POST_DETAIL = "post/{postId}"
    const val JOB_DETAIL = "job/{postId}"
    const val MENTOR_DETAIL = "mentor/{handle}"
    const val USER_PROFILE = "user/{handle}"

    fun postDetail(postId: Long) = "post/$postId"
    fun jobDetail(postId: Long) = "job/$postId"
    fun mentorDetail(handle: String) = "mentor/${Uri.encode(handle)}"
    fun userProfile(handle: String) = "user/${Uri.encode(handle)}"
}

private data class TopTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TopTabs = listOf(
    TopTabItem(
        route = GfgRoutes.FEED,
        label = "Feed",
        selectedIcon = Icons.Rounded.DynamicFeed,
        unselectedIcon = Icons.Outlined.DynamicFeed,
        testTag = "tab_feed",
    ),
    TopTabItem(
        route = GfgRoutes.MENTORS,
        label = "Mentors",
        selectedIcon = Icons.Rounded.Group,
        unselectedIcon = Icons.Outlined.Group,
        testTag = "tab_mentors",
    ),
    TopTabItem(
        route = GfgRoutes.PULSE,
        label = "Pulse",
        selectedIcon = Icons.Rounded.LocalFireDepartment,
        unselectedIcon = Icons.Outlined.LocalFireDepartment,
        testTag = "tab_pulse",
    ),
    TopTabItem(
        route = GfgRoutes.JOBS,
        label = "Jobs",
        selectedIcon = Icons.Rounded.Work,
        unselectedIcon = Icons.Outlined.WorkOutline,
        testTag = "tab_jobs",
    ),
    TopTabItem(
        route = GfgRoutes.PROFILE,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "tab_profile",
    ),
)

@Composable
fun GfgConnectApp(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = currentDestination?.route in TopTabs.map { it.route }

    var mediaUrls by remember { mutableStateOf<List<String>>(emptyList()) }
    var mediaInitialIndex by remember { mutableIntStateOf(0) }

    val openMedia: (List<String>, Int) -> Unit = { urls, index ->
        if (urls.isNotEmpty()) {
            mediaUrls = urls
            mediaInitialIndex = index
            navController.navigate(GfgRoutes.MEDIA_VIEWER)
        }
    }

    val feedViewModel: FeedViewModel = viewModel(
        factory = remember { FeedViewModel.factory(container.repository, container.preferencesStore) }
    )
    val jobsViewModel: JobsViewModel = viewModel(
        factory = remember { JobsViewModel.factory(container.repository) }
    )
    val mentorsViewModel: MentorsViewModel = viewModel(
        factory = remember { MentorsViewModel.factory(container.repository, container.preferencesStore) }
    )
    val profileViewModel: UserProfileViewModel = viewModel(
        factory = remember { UserProfileViewModel.factory(null, container.repository, container.preferencesStore) }
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(GfgCanvas),
    ) {
        val useNavRail = maxWidth >= 600.dp

        val navigateTopTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        if (useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isTopLevel) {
                    NavigationRail(
                        containerColor = GfgSurfaceNav,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        TopTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GfgGreenMint,
                                    selectedTextColor = GfgGreenMint,
                                    unselectedIconColor = GfgTextMuted,
                                    unselectedTextColor = GfgTextMuted,
                                    indicatorColor = GfgGreenTint,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                    VerticalDivider(color = GfgBorderHairline)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (isTopLevel) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier),
                ) {
                    GfgNavHost(
                        navController = navController,
                        container = container,
                        feedViewModel = feedViewModel,
                        jobsViewModel = jobsViewModel,
                        mentorsViewModel = mentorsViewModel,
                        profileViewModel = profileViewModel,
                        mediaUrls = mediaUrls,
                        mediaInitialIndex = mediaInitialIndex,
                        onOpenMedia = openMedia,
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = GfgCanvas,
                contentWindowInsets = if (isTopLevel) WindowInsets.statusBars else WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (isTopLevel) {
                        Box {
                            HorizontalDivider(color = GfgBorderHairline)
                            NavigationBar(
                                containerColor = GfgSurfaceNav,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                TopTabs.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = GfgGreenMint,
                                            selectedTextColor = GfgGreenMint,
                                            unselectedIconColor = GfgTextMuted,
                                            unselectedTextColor = GfgTextMuted,
                                            indicatorColor = GfgGreenTint,
                                        ),
                                        modifier = Modifier.testTag(tab.testTag),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    GfgNavHost(
                        navController = navController,
                        container = container,
                        feedViewModel = feedViewModel,
                        jobsViewModel = jobsViewModel,
                        mentorsViewModel = mentorsViewModel,
                        profileViewModel = profileViewModel,
                        mediaUrls = mediaUrls,
                        mediaInitialIndex = mediaInitialIndex,
                        onOpenMedia = openMedia,
                    )
                }
            }
        }
    }
}

@Composable
private fun GfgNavHost(
    navController: NavHostController,
    container: AppContainer,
    feedViewModel: FeedViewModel,
    jobsViewModel: JobsViewModel,
    mentorsViewModel: MentorsViewModel,
    profileViewModel: UserProfileViewModel,
    mediaUrls: List<String>,
    mediaInitialIndex: Int,
    onOpenMedia: (List<String>, Int) -> Unit,
) {
    val openPostOrJob: (Long) -> Unit = { id ->
        val cached = container.repository.getCachedPost(id)
        if (cached?.isJobPost == true) {
            navController.navigate(GfgRoutes.jobDetail(id))
        } else {
            navController.navigate(GfgRoutes.postDetail(id))
        }
    }

    NavHost(
        navController = navController,
        startDestination = GfgRoutes.FEED,
    ) {
        composable(GfgRoutes.PULSE) {
            PulseReelsScreen(
                viewModel = feedViewModel,
                onOpenPost = openPostOrJob,
                onOpenUser = { handle -> navController.navigate(GfgRoutes.userProfile(handle)) },
                onOpenMedia = onOpenMedia,
                onOpenAbout = { navController.navigate(GfgRoutes.ABOUT) },
            )
        }

        composable(GfgRoutes.FEED) {
            FeedScreen(
                viewModel = feedViewModel,
                onOpenPost = openPostOrJob,
                onOpenUser = { handle -> navController.navigate(GfgRoutes.userProfile(handle)) },
                onOpenMedia = onOpenMedia,
                onOpenAbout = { navController.navigate(GfgRoutes.ABOUT) },
            )
        }

        composable(GfgRoutes.JOBS) {
            JobsScreen(
                viewModel = jobsViewModel,
                onOpenJob = { id -> navController.navigate(GfgRoutes.jobDetail(id)) },
                onOpenAbout = { navController.navigate(GfgRoutes.ABOUT) },
            )
        }

        composable(GfgRoutes.MENTORS) {
            MentorsScreen(
                viewModel = mentorsViewModel,
                onOpenMentor = { handle -> navController.navigate(GfgRoutes.mentorDetail(handle)) },
                onOpenAbout = { navController.navigate(GfgRoutes.ABOUT) },
            )
        }

        composable(GfgRoutes.PROFILE) {
            ProfileScreen(
                viewModel = profileViewModel,
                onOpenPost = openPostOrJob,
                onOpenMentor = { handle -> navController.navigate(GfgRoutes.mentorDetail(handle)) },
                onOpenUser = { handle -> navController.navigate(GfgRoutes.userProfile(handle)) },
                onOpenMedia = onOpenMedia,
                onOpenAbout = { navController.navigate(GfgRoutes.ABOUT) },
            )
        }

        composable(GfgRoutes.ABOUT) {
            AboutScreen(
                onBack = { navController.popBackStack() },
                onOpenCreatorProfile = { handle -> navController.navigate(GfgRoutes.userProfile(handle)) },
            )
        }

        composable(GfgRoutes.MEDIA_VIEWER) {
            MediaViewerScreen(
                urls = mediaUrls,
                initialIndex = mediaInitialIndex,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = GfgRoutes.JOB_DETAIL,
            arguments = listOf(navArgument("postId") { type = NavType.LongType }),
        ) { entry ->
            val postId = entry.arguments?.getLong("postId") ?: 0L
            val vm: JobDetailViewModel = viewModel(
                key = "job_$postId",
                factory = JobDetailViewModel.factory(
                    postId = postId,
                    repository = container.repository,
                    initialPost = jobsViewModel.getJobById(postId),
                ),
            )
            JobDetailScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = GfgRoutes.POST_DETAIL,
            arguments = listOf(navArgument("postId") { type = NavType.LongType }),
        ) { entry ->
            val postId = entry.arguments?.getLong("postId") ?: 0L
            val vm: PostDetailViewModel = viewModel(
                key = "post_$postId",
                factory = PostDetailViewModel.factory(postId, container.repository, container.preferencesStore),
            )
            PostDetailScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenUser = { handle -> navController.navigate(GfgRoutes.userProfile(handle)) },
                onOpenMedia = onOpenMedia,
            )
        }

        composable(
            route = GfgRoutes.MENTOR_DETAIL,
            arguments = listOf(navArgument("handle") { type = NavType.StringType }),
        ) { entry ->
            val handle = Uri.decode(entry.arguments?.getString("handle").orEmpty())
            val vm: MentorDetailViewModel = viewModel(
                key = "mentor_$handle",
                factory = MentorDetailViewModel.factory(handle, container.repository, container.preferencesStore),
            )
            MentorDetailScreen(
                handle = handle,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenUserProfile = { h -> navController.navigate(GfgRoutes.userProfile(h)) },
            )
        }

        composable(
            route = GfgRoutes.USER_PROFILE,
            arguments = listOf(navArgument("handle") { type = NavType.StringType }),
        ) { entry ->
            val handle = Uri.decode(entry.arguments?.getString("handle").orEmpty())
            val vm: UserProfileViewModel = viewModel(
                key = "user_$handle",
                factory = UserProfileViewModel.factory(handle, container.repository, container.preferencesStore),
            )
            PublicUserScreen(
                handle = handle,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenPost = openPostOrJob,
                onOpenMentor = { h -> navController.navigate(GfgRoutes.mentorDetail(h)) },
                onOpenMedia = onOpenMedia,
            )
        }
    }
}
