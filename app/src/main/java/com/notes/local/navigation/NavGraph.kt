package com.notes.local.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.notes.local.feature.detail.DetailScreen
import com.notes.local.feature.editor.EditorScreen
import com.notes.local.feature.home.HomeScreen
import com.notes.local.feature.review.DailyReviewScreen
import com.notes.local.feature.settings.SettingsScreen
import com.notes.local.feature.tags.TagManagerScreen

/**
 * 应用导航图
 */
@Composable
fun MemoNavGraph(
    navController: NavHostController,
    startDestination: String = Routes.HOME
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToEditor = { noteId -> navController.navigate(Routes.editorWithNoteId(noteId)) },
                onNavigateToDetail = { noteId -> navController.navigate(Routes.detailWithNoteId(noteId)) },
                onNavigateToTags = { navController.navigate(Routes.TAGS) },
                onNavigateToReview = { navController.navigate(Routes.REVIEW) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        
        composable("editor/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toLongOrNull() ?: Routes.EDITOR_DEFAULT_NOTE_ID
            EditorScreen(
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("detail/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toLongOrNull() ?: 0L
            DetailScreen(
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditor = { navController.navigate(Routes.editorWithNoteId(it)) }
            )
        }
        
        composable(Routes.TAGS) {
            TagManagerScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToNoteDetail = { noteId -> 
                    navController.navigate(Routes.detailWithNoteId(noteId)) 
                }
            )
        }
        
        composable(Routes.REVIEW) {
            DailyReviewScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
