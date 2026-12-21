package com.academymanager.shared.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.koin.compose.viewmodel.koinViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.academymanager.domain.model.UserRole
import com.academymanager.shared.presentation.accounts.AccountsManagerScreen
import com.academymanager.shared.presentation.attendance.AttendanceHistoryScreen
import com.academymanager.shared.presentation.attendance.AttendanceMarkingScreen
import com.academymanager.shared.presentation.attendance.MyAttendanceScreen
import com.academymanager.shared.presentation.attendance.StaffAttendanceScreen
import com.academymanager.shared.presentation.auth.AuthViewModel
import com.academymanager.shared.presentation.auth.GetStartedScreen
import com.academymanager.shared.presentation.auth.OtpVerificationScreen
import com.academymanager.shared.presentation.auth.SignInScreen
import com.academymanager.shared.presentation.auth.SplashScreen
import com.academymanager.shared.presentation.batches.AddEditBatchScreen
import com.academymanager.shared.presentation.batches.BatchDetailScreen
import com.academymanager.shared.presentation.batches.BatchListScreen
import com.academymanager.shared.presentation.coaches.ManageCoachesScreen
import com.academymanager.shared.presentation.dashboard.DashboardScreen
import com.academymanager.shared.presentation.enquiries.AddEnquiryScreen
import com.academymanager.shared.presentation.enquiries.EnquiriesScreen
import com.academymanager.shared.presentation.fees.FeeDetailScreen
import com.academymanager.shared.presentation.fees.FeeListScreen
import com.academymanager.shared.presentation.locations.LocationsScreen
import com.academymanager.shared.presentation.managers.OperationsManagersScreen
import com.academymanager.shared.presentation.notifications.NotificationCenterScreen
import com.academymanager.shared.presentation.owner.AttendanceSettingsScreen
import com.academymanager.shared.presentation.owner.BatchSignupsScreen
import com.academymanager.shared.presentation.owner.BillingScreen
import com.academymanager.shared.presentation.owner.CommunicatorScreen
import com.academymanager.shared.presentation.owner.DropoutPoolScreen
import com.academymanager.shared.presentation.owner.FeePaymentsScreen
import com.academymanager.shared.presentation.owner.HolidayCalendarScreen
import com.academymanager.shared.presentation.owner.OwnerAllBatchesScreen
import com.academymanager.shared.presentation.owner.OwnerAllStudentsScreen
import com.academymanager.shared.presentation.owner.OwnerPanelScreen
import com.academymanager.shared.presentation.owner.SubscriptionScreen
import com.academymanager.shared.presentation.owner.TournamentFeesScreen
import com.academymanager.shared.presentation.owner.TournamentsScreen
import com.academymanager.shared.presentation.uniforms.UniformsScreen
import com.academymanager.shared.presentation.webmodules.AppearanceSettingsScreen
import com.academymanager.shared.presentation.webmodules.BatchSignupsScreen
import com.academymanager.shared.presentation.webmodules.BrowseScreen
import com.academymanager.shared.presentation.webmodules.CoursesScreen
import com.academymanager.shared.presentation.webmodules.ExamsScreen
import com.academymanager.shared.presentation.webmodules.FeeLedgerScreen
import com.academymanager.shared.presentation.webmodules.RegistrationLinksScreen
import com.academymanager.shared.presentation.webmodules.StudentAccountsScreen
import com.academymanager.shared.presentation.webmodules.StudentBulkImportScreen
import com.academymanager.shared.presentation.webmodules.TournamentShareScreen
import com.academymanager.shared.presentation.webmodules.TrainingSchedulesScreen
import com.academymanager.shared.presentation.webmodules.WhatsAppImportScreen
import com.academymanager.shared.presentation.settings.AcademySettingsScreen
import com.academymanager.shared.presentation.settings.EditProfileScreen
import com.academymanager.shared.presentation.settings.FeedbackScreen
import com.academymanager.shared.presentation.parentportal.ParentChangePasswordScreen
import com.academymanager.shared.presentation.parentportal.ParentChildDetailScreen
import com.academymanager.shared.presentation.parentportal.ParentPortalScreen
import com.academymanager.shared.presentation.settings.HelpFaqScreen
import com.academymanager.shared.presentation.studentportal.StudentCertificatesScreen
import com.academymanager.shared.presentation.studentportal.StudentPortalScreen
import com.academymanager.shared.presentation.studentportal.StudentProgressScreen
import com.academymanager.shared.presentation.settings.SkillManagementScreen
import com.academymanager.shared.presentation.students.AddEditStudentScreen
import com.academymanager.shared.presentation.students.StudentDetailScreen
import com.academymanager.shared.presentation.students.StudentListScreen
import com.academymanager.shared.presentation.updates.AcademyUpdatesScreen
import com.academymanager.shared.presentation.updates.CreateUpdateScreen
import androidx.compose.runtime.rememberCoroutineScope
import com.academymanager.domain.repository.AuthRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Auth : Screen("auth")
    object GetStarted : Screen("get_started")
    object OtpVerification : Screen("otp_verification")
    object Dashboard : Screen("dashboard")
    object StudentList : Screen("student_list")
    object StudentDetail : Screen("student_detail/{studentId}") {
        fun createRoute(studentId: String) = "student_detail/$studentId"
    }
    object AddStudent : Screen("add_student?batchId={batchId}") {
        fun createRoute(batchId: String = "") = if (batchId.isBlank()) "add_student" else "add_student?batchId=$batchId"
    }
    object AddEnquiry : Screen("add_enquiry?batchId={batchId}") {
        fun createRoute(batchId: String = "") = if (batchId.isBlank()) "add_enquiry" else "add_enquiry?batchId=$batchId"
    }
    object EditStudent : Screen("edit_student/{studentId}") {
        fun createRoute(studentId: String) = "edit_student/$studentId"
    }
    object BatchList : Screen("batch_list")
    object BatchDetail : Screen("batch_detail/{batchId}") {
        fun createRoute(batchId: String) = "batch_detail/$batchId"
    }
    object AddBatch : Screen("add_batch")
    object EditBatch : Screen("edit_batch/{batchId}") {
        fun createRoute(batchId: String) = "edit_batch/$batchId"
    }
    object AttendanceMarking : Screen("attendance_marking/{batchId}") {
        fun createRoute(batchId: String) = "attendance_marking/$batchId"
    }
    object AttendanceHistory : Screen("attendance_history/{batchId}") {
        fun createRoute(batchId: String) = "attendance_history/$batchId"
    }
    object FeeList : Screen("fee_list")
    object FeeDetail : Screen("fee_detail/{feeId}") {
        fun createRoute(feeId: String) = "fee_detail/$feeId"
    }
    object NotificationCenter : Screen("notification_center")
    object ManageCoaches : Screen("manage_coaches")
    object Locations : Screen("locations")
    object OperationsManagers : Screen("operations_managers")
    object Enquiries : Screen("enquiries")
    object StaffAttendance : Screen("staff_attendance")
    object AccountsManager : Screen("accounts_manager")
    object MyAttendance : Screen("my_attendance")
    object AcademySettings : Screen("academy_settings")
    object AcademyUpdates : Screen("academy_updates")
    object OwnerPanel : Screen("owner_panel")
    object OwnerAllBatches : Screen("owner_all_batches")
    object OwnerAllStudents : Screen("owner_all_students")
    object AttendanceSettings : Screen("attendance_settings")
    object BatchSignups : Screen("batch_signups")
    object FeePayments : Screen("fee_payments")
    object Billing : Screen("billing")
    object Holidays : Screen("holidays")
    object Subscription : Screen("subscription")
    object TournamentFees : Screen("tournament_fees")
    object Tournaments : Screen("tournaments")
    object Uniforms : Screen("uniforms")
    object FeeLedger : Screen("fee_ledger")
    object StudentAccounts : Screen("student_accounts")
    object RegistrationLinks : Screen("registration_links")
    object Courses : Screen("courses")
    object Browse : Screen("browse")
    object TrainingSchedules : Screen("training_schedules")
    object Exams : Screen("exams")
    object AppearanceSettings : Screen("appearance_settings")
    object StudentBulkImport : Screen("student_bulk_import")
    object WhatsAppImport : Screen("whatsapp_import")
    object TournamentShare : Screen("tournament_share")
    object SkillManagement : Screen("skill_management")
    object DropoutPool : Screen("dropout_pool")
    object Feedback : Screen("feedback")
    object HelpFaq : Screen("help_faq")
    object StudentProgress : Screen("student_progress")
    object StudentCertificates : Screen("student_certificates")
    object ParentChildCertificates : Screen("parent_child_certificates/{studentId}") {
        fun createRoute(studentId: String) = "parent_child_certificates/$studentId"
    }
    object EditProfile : Screen("edit_profile")
    object Communicator : Screen("communicator")
    object CreateUpdate : Screen("create_update?updateId={updateId}") {
        fun createRoute(updateId: String = "") = if (updateId.isBlank()) "create_update" else "create_update?updateId=$updateId"
    }

    // Coach-specific
    object CoachDashboard : Screen("coach_dashboard")
    object CoachBatchList : Screen("coach_batch_list")

    // Parent-specific
    object ParentDashboard : Screen("parent_dashboard")
    object StudentDashboard : Screen("student_dashboard")
    object ParentChildDetail : Screen("parent_child_detail/{studentId}") {
        fun createRoute(studentId: String) = "parent_child_detail/$studentId"
    }
    object ParentChangePassword : Screen("parent_change_password")
    object ParentFeeList : Screen("parent_fee_list")
}

private fun NavHostController.safePopBackStack() {
    if (previousBackStackEntry != null) {
        popBackStack()
    }
}

private fun UserRole.toGraphRoute(): String = when (this) {
    UserRole.OWNER -> "owner_graph"
    UserRole.COACH -> "coach_graph"
    UserRole.PARENT -> "parent_graph"
    UserRole.STUDENT -> "student_graph"
}

@Composable
fun AcademyNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = "auth_graph",
    userRole: UserRole? = null
) {
    val resolvedStartDestination = userRole?.toGraphRoute() ?: startDestination
    val authRepository: AuthRepository = koinInject()
    val signOutScope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = resolvedStartDestination
    ) {
        // Auth Graph
        navigation(startDestination = Screen.Splash.route, route = "auth_graph") {
            composable(
                route = Screen.Splash.route,
                exitTransition = { fadeOut(tween(350)) }
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("auth_graph")
                }
                val authViewModel: AuthViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
                SplashScreen(
                    onNavigateToSignIn = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onAlreadyLoggedIn = { role ->
                        navController.navigate(role.toGraphRoute()) {
                            popUpTo("auth_graph") { inclusive = true }
                        }
                    },
                    viewModel = authViewModel
                )
            }
            composable(
                route = Screen.Auth.route,
                enterTransition = { fadeIn(tween(350)) },
                exitTransition = {
                    slideOutHorizontally(tween(360, easing = FastOutSlowInEasing)) { -it / 3 } +
                        fadeOut(tween(260))
                },
                popEnterTransition = {
                    slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { -it / 3 } +
                        fadeIn(tween(300))
                }
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("auth_graph")
                }
                val authViewModel: AuthViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
                SignInScreen(
                    onOtpSent = {
                        navController.navigate(Screen.OtpVerification.route)
                    },
                    onGetStartedClick = {
                        navController.navigate(Screen.GetStarted.route)
                    },
                    onAuthSuccess = { role ->
                        navController.navigate(role.toGraphRoute()) {
                            popUpTo("auth_graph") { inclusive = true }
                        }
                    },
                    viewModel = authViewModel
                )
            }
            composable(
                route = Screen.GetStarted.route,
                enterTransition = {
                    slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { it } +
                        fadeIn(tween(300))
                },
                popExitTransition = {
                    slideOutHorizontally(tween(360, easing = FastOutSlowInEasing)) { it } +
                        fadeOut(tween(260))
                }
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("auth_graph")
                }
                val authViewModel: AuthViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
                GetStartedScreen(
                    onBack = { navController.safePopBackStack() },
                    viewModel = authViewModel
                )
            }
            composable(Screen.OtpVerification.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("auth_graph")
                }
                val authViewModel: AuthViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
                OtpVerificationScreen(
                    onBack = { navController.safePopBackStack() },
                    onAuthSuccess = { role ->
                        navController.navigate(role.toGraphRoute()) {
                            popUpTo("auth_graph") { inclusive = true }
                        }
                    },
                    viewModel = authViewModel
                )
            }
        }

        // Owner Graph
        navigation(startDestination = Screen.Dashboard.route, route = "owner_graph") {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToStudents = { navController.navigate(Screen.StudentList.route) },
                    onNavigateToBatches = { navController.navigate(Screen.BatchList.route) },
                    onNavigateToFees = { navController.navigate(Screen.FeeList.route) },
                    onNavigateToNotifications = { navController.navigate(Screen.NotificationCenter.route) },
                    onNavigateToAddStudent = { navController.navigate(Screen.AddStudent.createRoute()) },
                    onNavigateToAddBatch = { navController.navigate(Screen.AddBatch.route) },
                    onNavigateToCoaches = { navController.navigate(Screen.ManageCoaches.route) },
                    onNavigateToLocations = { navController.navigate(Screen.Locations.route) },
                    onNavigateToOpsManagers = { navController.navigate(Screen.OperationsManagers.route) },
                    onNavigateToEnquiries = { navController.navigate(Screen.Enquiries.route) },
                    onNavigateToStaffAttendance = { navController.navigate(Screen.StaffAttendance.route) },
                    onNavigateToAccountsManager = { navController.navigate(Screen.AccountsManager.route) },
                    onNavigateToMyAttendance = { navController.navigate(Screen.MyAttendance.route) },
                    onNavigateToAcademySettings = { navController.navigate(Screen.AcademySettings.route) },
                    onNavigateToAcademyUpdates = { navController.navigate(Screen.AcademyUpdates.route) },
                    onNavigateToOwnerPanel = { navController.navigate(Screen.OwnerPanel.route) },
                    onNavigateToHolidays = { navController.navigate(Screen.Holidays.route) },
                    onNavigateToBilling = { navController.navigate(Screen.Billing.route) },
                    onNavigateToSubscription = { navController.navigate(Screen.Subscription.route) },
                    onNavigateToCommunicator = { navController.navigate(Screen.Communicator.route) },
                    onNavigateToTournamentFees = { navController.navigate(Screen.TournamentFees.route) },
                    onNavigateToTournaments = { navController.navigate(Screen.Tournaments.route) },
                    onNavigateToUniforms = { navController.navigate(Screen.Uniforms.route) },
                    onNavigateToFeeLedger = { navController.navigate(Screen.FeeLedger.route) },
                    onNavigateToStudentAccounts = { navController.navigate(Screen.StudentAccounts.route) },
                    onNavigateToRegistrationLinks = { navController.navigate(Screen.RegistrationLinks.route) },
                    onNavigateToCourses = { navController.navigate(Screen.Courses.route) },
                    onNavigateToBrowse = { navController.navigate(Screen.Browse.route) },
                    onNavigateToTrainingSchedules = { navController.navigate(Screen.TrainingSchedules.route) },
                    onNavigateToExams = { navController.navigate(Screen.Exams.route) },
                    onNavigateToBatchSignups = { navController.navigate(Screen.BatchSignups.route) },
                    onNavigateToAppearanceSettings = { navController.navigate(Screen.AppearanceSettings.route) },
                    onNavigateToStudentBulkImport = { navController.navigate(Screen.StudentBulkImport.route) },
                    onNavigateToWhatsAppImport = { navController.navigate(Screen.WhatsAppImport.route) },
                    onNavigateToTournamentShare = { navController.navigate(Screen.TournamentShare.route) },
                    onNavigateToDropoutPool = { navController.navigate(Screen.DropoutPool.route) },
                    onNavigateToFeedback = { navController.navigate(Screen.Feedback.route) },
                    onNavigateToHelpFaq = { navController.navigate(Screen.HelpFaq.route) },
                    onNavigateToEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onStudentClick = { studentId ->
                        navController.navigate(Screen.StudentDetail.createRoute(studentId))
                    },
                    onFeeClick = { feeId ->
                        navController.navigate(Screen.FeeDetail.createRoute(feeId))
                    },
                    onBatchClick = { batchId ->
                        navController.navigate(Screen.BatchDetail.createRoute(batchId))
                    },
                    onEditBatch = { batchId ->
                        navController.navigate(Screen.EditBatch.createRoute(batchId))
                    },
                    onMarkAttendance = { batchId ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(batchId))
                    },
                    onAddEnquiry = { batchId ->
                        navController.navigate(Screen.AddEnquiry.createRoute(batchId))
                    },
                    onAddStudentForBatch = { batchId ->
                        navController.navigate(Screen.AddStudent.createRoute(batchId))
                    },
                    onLogout = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.StudentList.route) {
                StudentListScreen(
                    onNavigateBack = { navController.safePopBackStack() },
                    onStudentClick = { studentId ->
                        navController.navigate(Screen.StudentDetail.createRoute(studentId))
                    },
                    onAddStudentClick = { navController.navigate(Screen.AddStudent.createRoute()) },
                    onImportClick = { navController.navigate(Screen.StudentBulkImport.route) },
                    onInviteLinkClick = { navController.navigate(Screen.RegistrationLinks.route) }
                )
            }
            composable(
                route = Screen.StudentDetail.route,
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getString("studentId") ?: return@composable
                StudentDetailScreen(
                    studentId = studentId,
                    onNavigateBack = { navController.safePopBackStack() },
                    onEditStudentClick = { id ->
                        navController.navigate(Screen.EditStudent.createRoute(id))
                    },
                    onFeeClick = { feeId ->
                        navController.navigate(Screen.FeeDetail.createRoute(feeId))
                    }
                )
            }
            composable(
                route = Screen.AddStudent.route,
                arguments = listOf(navArgument("batchId") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                val preselectedBatchId = backStackEntry.arguments?.getString("batchId")?.takeIf { it.isNotBlank() }
                AddEditStudentScreen(
                    studentId = null,
                    preselectedBatchId = preselectedBatchId,
                    onNavigateBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.AddEnquiry.route,
                arguments = listOf(navArgument("batchId") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getString("batchId")?.takeIf { it.isNotBlank() }
                AddEnquiryScreen(
                    batchId = batchId,
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.EditStudent.route,
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getString("studentId") ?: return@composable
                AddEditStudentScreen(
                    studentId = studentId,
                    onNavigateBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.BatchList.route) {
                BatchListScreen(
                    onBatchClick = { batchId ->
                        navController.navigate(Screen.BatchDetail.createRoute(batchId))
                    },
                    onAddBatchClick = { navController.navigate(Screen.AddBatch.route) },
                    onEditBatch = { batchId ->
                        navController.navigate(Screen.EditBatch.createRoute(batchId))
                    },
                    onMarkAttendance = { batchId ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(batchId))
                    },
                    onAddEnquiry = { batchId ->
                        navController.navigate(Screen.AddEnquiry.createRoute(batchId))
                    },
                    onAddStudentForBatch = { batchId ->
                        navController.navigate(Screen.AddStudent.createRoute(batchId))
                    },
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.BatchDetail.route,
                arguments = listOf(navArgument("batchId") { type = NavType.StringType })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getString("batchId") ?: return@composable
                BatchDetailScreen(
                    batchId = batchId,
                    onBack = { navController.safePopBackStack() },
                    onEditBatch = { id ->
                        navController.navigate(Screen.EditBatch.createRoute(id))
                    },
                    onMarkAttendance = { id ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(id))
                    },
                    onViewAttendanceHistory = { id ->
                        navController.navigate(Screen.AttendanceHistory.createRoute(id))
                    },
                    onStudentClick = { studentId ->
                        navController.navigate(Screen.StudentDetail.createRoute(studentId))
                    },
                    onAddStudentForBatch = { id ->
                        navController.navigate(Screen.AddStudent.createRoute(id))
                    }
                )
            }
            composable(Screen.AddBatch.route) {
                AddEditBatchScreen(
                    batchId = null,
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.EditBatch.route,
                arguments = listOf(navArgument("batchId") { type = NavType.StringType })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getString("batchId") ?: return@composable
                AddEditBatchScreen(
                    batchId = batchId,
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.AttendanceMarking.route,
                arguments = listOf(navArgument("batchId") { type = NavType.StringType })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getString("batchId") ?: return@composable
                AttendanceMarkingScreen(
                    batchId = batchId,
                    onBack = { navController.safePopBackStack() },
                    onNavigateToHistory = { id ->
                        navController.navigate(Screen.AttendanceHistory.createRoute(id))
                    }
                )
            }
            composable(
                route = Screen.AttendanceHistory.route,
                arguments = listOf(navArgument("batchId") { type = NavType.StringType })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getString("batchId") ?: return@composable
                AttendanceHistoryScreen(
                    batchId = batchId,
                    onBack = { navController.safePopBackStack() },
                    onNavigateToMarking = { id ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(id))
                    }
                )
            }
            composable(Screen.FeeList.route) {
                FeeListScreen(
                    onInvoiceClick = { feeId ->
                        navController.navigate(Screen.FeeDetail.createRoute(feeId))
                    },
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.FeeDetail.route,
                arguments = listOf(navArgument("feeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val feeId = backStackEntry.arguments?.getString("feeId") ?: return@composable
                FeeDetailScreen(
                    feeId = feeId,
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.NotificationCenter.route) {
                NotificationCenterScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.ManageCoaches.route) {
                ManageCoachesScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.Locations.route) {
                LocationsScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.OperationsManagers.route) {
                OperationsManagersScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.Enquiries.route) {
                EnquiriesScreen(
                    onBack = { navController.safePopBackStack() },
                    onAddEnquiry = { navController.navigate(Screen.AddEnquiry.createRoute("")) }
                )
            }
            composable(Screen.StaffAttendance.route) {
                StaffAttendanceScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.AccountsManager.route) {
                AccountsManagerScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.MyAttendance.route) {
                MyAttendanceScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.AcademySettings.route) {
                AcademySettingsScreen(
                    onBack = { navController.safePopBackStack() },
                    onNavigateToSkillManagement = { navController.navigate(Screen.SkillManagement.route) }
                )
            }
            composable(Screen.SkillManagement.route) {
                SkillManagementScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.DropoutPool.route) {
                DropoutPoolScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Feedback.route) {
                FeedbackScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.HelpFaq.route) {
                HelpFaqScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.AcademyUpdates.route) {
                AcademyUpdatesScreen(
                    onBack = { navController.safePopBackStack() },
                    onPublishUpdate = { navController.navigate(Screen.CreateUpdate.createRoute()) },
                    onEditUpdate = { id -> navController.navigate(Screen.CreateUpdate.createRoute(id)) }
                )
            }
            composable(Screen.OwnerPanel.route) {
                OwnerPanelScreen(
                    onBack = { navController.safePopBackStack() },
                    onNavigateToCoaches = { navController.navigate(Screen.ManageCoaches.route) },
                    onNavigateToManagers = { navController.navigate(Screen.OperationsManagers.route) },
                    onNavigateToLocations = { navController.navigate(Screen.Locations.route) },
                    onNavigateToAllStudents = { navController.navigate(Screen.OwnerAllStudents.route) },
                    onNavigateToAllBatches = { navController.navigate(Screen.OwnerAllBatches.route) },
                    onNavigateToAcademyUpdates = { navController.navigate(Screen.AcademyUpdates.route) },
                    onNavigateToFees = { navController.navigate(Screen.FeeList.route) },
                    onNavigateToFeePayments = { navController.navigate(Screen.FeePayments.route) },
                    onNavigateToBilling = { navController.navigate(Screen.Billing.route) },
                    onNavigateToHolidays = { navController.navigate(Screen.Holidays.route) },
                    onNavigateToBatchSignups = { navController.navigate(Screen.BatchSignups.route) },
                    onNavigateToSettings = { navController.navigate(Screen.AttendanceSettings.route) },
                    onNavigateToStaffAttendance = { navController.navigate(Screen.StaffAttendance.route) }
                )
            }
            composable(Screen.Billing.route) {
                BillingScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Holidays.route) {
                HolidayCalendarScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Subscription.route) {
                SubscriptionScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.TournamentFees.route) {
                TournamentFeesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Tournaments.route) {
                TournamentsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Uniforms.route) {
                UniformsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.FeeLedger.route) {
                FeeLedgerScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.StudentAccounts.route) {
                StudentAccountsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.RegistrationLinks.route) {
                RegistrationLinksScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Courses.route) {
                CoursesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Browse.route) {
                BrowseScreen(
                    onBack = { navController.safePopBackStack() },
                    onOpenStudent = { id -> navController.navigate(Screen.StudentDetail.createRoute(id)) },
                    onOpenBatch = { id -> navController.navigate(Screen.BatchDetail.createRoute(id)) }
                )
            }
            composable(Screen.TrainingSchedules.route) {
                TrainingSchedulesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Exams.route) {
                ExamsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.BatchSignups.route) {
                BatchSignupsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.AppearanceSettings.route) {
                AppearanceSettingsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.StudentBulkImport.route) {
                StudentBulkImportScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.WhatsAppImport.route) {
                WhatsAppImportScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.TournamentShare.route) {
                TournamentShareScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Communicator.route) {
                CommunicatorScreen(
                    onBack = { navController.safePopBackStack() },
                    onOpenWhatsAppImport = { navController.navigate(Screen.WhatsAppImport.route) }
                )
            }
            composable(Screen.AttendanceSettings.route) {
                AttendanceSettingsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.BatchSignups.route) {
                BatchSignupsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.FeePayments.route) {
                FeePaymentsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.OwnerAllBatches.route) {
                OwnerAllBatchesScreen(
                    onBack = { navController.safePopBackStack() },
                    onBatchClick = { batchId -> navController.navigate(Screen.BatchDetail.createRoute(batchId)) }
                )
            }
            composable(Screen.OwnerAllStudents.route) {
                OwnerAllStudentsScreen(
                    onBack = { navController.safePopBackStack() },
                    onStudentClick = { studentId -> navController.navigate(Screen.StudentDetail.createRoute(studentId)) }
                )
            }
            composable(
                route = Screen.CreateUpdate.route,
                arguments = listOf(navArgument("updateId") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                val updateId = backStackEntry.arguments?.getString("updateId")?.takeIf { it.isNotBlank() }
                CreateUpdateScreen(
                    updateId = updateId,
                    onBack = { navController.safePopBackStack() }
                )
            }
        }

        // Coach Graph
        navigation(startDestination = Screen.CoachDashboard.route, route = "coach_graph") {
            composable(Screen.CoachDashboard.route) {
                DashboardScreen(
                    onNavigateToStudents = { navController.navigate(Screen.StudentList.route) },
                    onNavigateToBatches = { navController.navigate(Screen.CoachBatchList.route) },
                    onNavigateToFees = { navController.navigate(Screen.FeeList.route) },
                    onNavigateToNotifications = { navController.navigate(Screen.NotificationCenter.route) },
                    onNavigateToAddStudent = { navController.navigate(Screen.AddStudent.createRoute()) },
                    onNavigateToAddBatch = { navController.navigate(Screen.AddBatch.route) },
                    onNavigateToCoaches = { navController.navigate(Screen.ManageCoaches.route) },
                    onNavigateToLocations = { navController.navigate(Screen.Locations.route) },
                    onNavigateToOpsManagers = { navController.navigate(Screen.OperationsManagers.route) },
                    onNavigateToEnquiries = { navController.navigate(Screen.Enquiries.route) },
                    onNavigateToStaffAttendance = { navController.navigate(Screen.StaffAttendance.route) },
                    onNavigateToAccountsManager = { navController.navigate(Screen.AccountsManager.route) },
                    onNavigateToMyAttendance = { navController.navigate(Screen.MyAttendance.route) },
                    onNavigateToAcademySettings = { navController.navigate(Screen.AcademySettings.route) },
                    onNavigateToAcademyUpdates = { navController.navigate(Screen.AcademyUpdates.route) },
                    onNavigateToOwnerPanel = { navController.navigate(Screen.OwnerPanel.route) },
                    onNavigateToHolidays = { navController.navigate(Screen.Holidays.route) },
                    onNavigateToBilling = { navController.navigate(Screen.Billing.route) },
                    onNavigateToSubscription = { navController.navigate(Screen.Subscription.route) },
                    onNavigateToCommunicator = { navController.navigate(Screen.Communicator.route) },
                    onNavigateToTournamentFees = { navController.navigate(Screen.TournamentFees.route) },
                    onNavigateToTournaments = { navController.navigate(Screen.Tournaments.route) },
                    onNavigateToUniforms = { navController.navigate(Screen.Uniforms.route) },
                    onNavigateToFeeLedger = { navController.navigate(Screen.FeeLedger.route) },
                    onNavigateToStudentAccounts = { navController.navigate(Screen.StudentAccounts.route) },
                    onNavigateToRegistrationLinks = { navController.navigate(Screen.RegistrationLinks.route) },
                    onNavigateToCourses = { navController.navigate(Screen.Courses.route) },
                    onNavigateToBrowse = { navController.navigate(Screen.Browse.route) },
                    onNavigateToTrainingSchedules = { navController.navigate(Screen.TrainingSchedules.route) },
                    onNavigateToExams = { navController.navigate(Screen.Exams.route) },
                    onNavigateToBatchSignups = { navController.navigate(Screen.BatchSignups.route) },
                    onNavigateToAppearanceSettings = { navController.navigate(Screen.AppearanceSettings.route) },
                    onNavigateToStudentBulkImport = { navController.navigate(Screen.StudentBulkImport.route) },
                    onNavigateToWhatsAppImport = { navController.navigate(Screen.WhatsAppImport.route) },
                    onNavigateToTournamentShare = { navController.navigate(Screen.TournamentShare.route) },
                    onNavigateToDropoutPool = { navController.navigate(Screen.DropoutPool.route) },
                    onNavigateToFeedback = { navController.navigate(Screen.Feedback.route) },
                    onNavigateToHelpFaq = { navController.navigate(Screen.HelpFaq.route) },
                    onNavigateToEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onStudentClick = { studentId ->
                        navController.navigate(Screen.StudentDetail.createRoute(studentId))
                    },
                    onFeeClick = { feeId ->
                        navController.navigate(Screen.FeeDetail.createRoute(feeId))
                    },
                    onBatchClick = { batchId ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(batchId))
                    },
                    onEditBatch = { batchId ->
                        navController.navigate(Screen.EditBatch.createRoute(batchId))
                    },
                    onMarkAttendance = { batchId ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(batchId))
                    },
                    onAddEnquiry = { batchId ->
                        navController.navigate(Screen.AddEnquiry.createRoute(batchId))
                    },
                    onAddStudentForBatch = { batchId ->
                        navController.navigate(Screen.AddStudent.createRoute(batchId))
                    },
                    onLogout = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.CoachBatchList.route) {
                BatchListScreen(
                    onBatchClick = { batchId ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(batchId))
                    },
                    onAddBatchClick = {},
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.AttendanceMarking.route,
                arguments = listOf(navArgument("batchId") { type = NavType.StringType })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getString("batchId") ?: return@composable
                AttendanceMarkingScreen(
                    batchId = batchId,
                    onBack = { navController.safePopBackStack() },
                    onNavigateToHistory = { id ->
                        navController.navigate(Screen.AttendanceHistory.createRoute(id))
                    }
                )
            }
            composable(
                route = Screen.AttendanceHistory.route,
                arguments = listOf(navArgument("batchId") { type = NavType.StringType })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getString("batchId") ?: return@composable
                AttendanceHistoryScreen(
                    batchId = batchId,
                    onBack = { navController.safePopBackStack() },
                    onNavigateToMarking = { id ->
                        navController.navigate(Screen.AttendanceMarking.createRoute(id))
                    }
                )
            }
            composable(Screen.NotificationCenter.route) {
                NotificationCenterScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.ManageCoaches.route) {
                ManageCoachesScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.Locations.route) {
                LocationsScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.OperationsManagers.route) {
                OperationsManagersScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.Enquiries.route) {
                EnquiriesScreen(
                    onBack = { navController.safePopBackStack() },
                    onAddEnquiry = { navController.navigate(Screen.AddEnquiry.createRoute("")) }
                )
            }
            composable(Screen.StaffAttendance.route) {
                StaffAttendanceScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.AccountsManager.route) {
                AccountsManagerScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.MyAttendance.route) {
                MyAttendanceScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.AcademySettings.route) {
                AcademySettingsScreen(
                    onBack = { navController.safePopBackStack() },
                    onNavigateToSkillManagement = { navController.navigate(Screen.SkillManagement.route) }
                )
            }
            composable(Screen.SkillManagement.route) {
                SkillManagementScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.DropoutPool.route) {
                DropoutPoolScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Feedback.route) {
                FeedbackScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.HelpFaq.route) {
                HelpFaqScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.AcademyUpdates.route) {
                AcademyUpdatesScreen(
                    onBack = { navController.safePopBackStack() },
                    onPublishUpdate = { navController.navigate(Screen.CreateUpdate.createRoute()) },
                    onEditUpdate = { id -> navController.navigate(Screen.CreateUpdate.createRoute(id)) }
                )
            }
            composable(Screen.OwnerPanel.route) {
                OwnerPanelScreen(
                    onBack = { navController.safePopBackStack() },
                    onNavigateToCoaches = { navController.navigate(Screen.ManageCoaches.route) },
                    onNavigateToManagers = { navController.navigate(Screen.OperationsManagers.route) },
                    onNavigateToLocations = { navController.navigate(Screen.Locations.route) },
                    onNavigateToAllStudents = { navController.navigate(Screen.OwnerAllStudents.route) },
                    onNavigateToAllBatches = { navController.navigate(Screen.OwnerAllBatches.route) },
                    onNavigateToAcademyUpdates = { navController.navigate(Screen.AcademyUpdates.route) },
                    onNavigateToFees = { navController.navigate(Screen.FeeList.route) },
                    onNavigateToFeePayments = { navController.navigate(Screen.FeePayments.route) },
                    onNavigateToBilling = { navController.navigate(Screen.Billing.route) },
                    onNavigateToHolidays = { navController.navigate(Screen.Holidays.route) },
                    onNavigateToBatchSignups = { navController.navigate(Screen.BatchSignups.route) },
                    onNavigateToSettings = { navController.navigate(Screen.AttendanceSettings.route) },
                    onNavigateToStaffAttendance = { navController.navigate(Screen.StaffAttendance.route) }
                )
            }
            composable(Screen.Billing.route) {
                BillingScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Holidays.route) {
                HolidayCalendarScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Subscription.route) {
                SubscriptionScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.TournamentFees.route) {
                TournamentFeesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Tournaments.route) {
                TournamentsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Uniforms.route) {
                UniformsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.FeeLedger.route) {
                FeeLedgerScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.StudentAccounts.route) {
                StudentAccountsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.RegistrationLinks.route) {
                RegistrationLinksScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Courses.route) {
                CoursesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Browse.route) {
                BrowseScreen(
                    onBack = { navController.safePopBackStack() },
                    onOpenStudent = { id -> navController.navigate(Screen.StudentDetail.createRoute(id)) },
                    onOpenBatch = { id -> navController.navigate(Screen.BatchDetail.createRoute(id)) }
                )
            }
            composable(Screen.TrainingSchedules.route) {
                TrainingSchedulesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Exams.route) {
                ExamsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.BatchSignups.route) {
                BatchSignupsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.AppearanceSettings.route) {
                AppearanceSettingsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.StudentBulkImport.route) {
                StudentBulkImportScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.WhatsAppImport.route) {
                WhatsAppImportScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.TournamentShare.route) {
                TournamentShareScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Communicator.route) {
                CommunicatorScreen(
                    onBack = { navController.safePopBackStack() },
                    onOpenWhatsAppImport = { navController.navigate(Screen.WhatsAppImport.route) }
                )
            }
            composable(Screen.AttendanceSettings.route) {
                AttendanceSettingsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.BatchSignups.route) {
                BatchSignupsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.FeePayments.route) {
                FeePaymentsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.OwnerAllBatches.route) {
                OwnerAllBatchesScreen(
                    onBack = { navController.safePopBackStack() },
                    onBatchClick = { batchId -> navController.navigate(Screen.BatchDetail.createRoute(batchId)) }
                )
            }
            composable(Screen.OwnerAllStudents.route) {
                OwnerAllStudentsScreen(
                    onBack = { navController.safePopBackStack() },
                    onStudentClick = { studentId -> navController.navigate(Screen.StudentDetail.createRoute(studentId)) }
                )
            }
            composable(
                route = Screen.CreateUpdate.route,
                arguments = listOf(navArgument("updateId") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                val updateId = backStackEntry.arguments?.getString("updateId")?.takeIf { it.isNotBlank() }
                CreateUpdateScreen(
                    updateId = updateId,
                    onBack = { navController.safePopBackStack() }
                )
            }
        }

        // Student Graph
        navigation(startDestination = Screen.StudentDashboard.route, route = "student_graph") {
            composable(Screen.StudentDashboard.route) {
                StudentPortalScreen(
                    onNavigateToEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onNavigateToProgress = { navController.navigate(Screen.StudentProgress.route) },
                    onNavigateToCertificates = { navController.navigate(Screen.StudentCertificates.route) },
                    onNavigateToUpdates = { navController.navigate(Screen.AcademyUpdates.route) },
                    onNavigateToHolidays = { navController.navigate(Screen.Holidays.route) },
                    onLogout = {
                        signOutScope.launch {
                            authRepository.signOut()
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable(Screen.StudentProgress.route) {
                StudentProgressScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.StudentCertificates.route) {
                StudentCertificatesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.AcademyUpdates.route) {
                AcademyUpdatesScreen(
                    onBack = { navController.safePopBackStack() },
                    onPublishUpdate = {},
                    onEditUpdate = {}
                )
            }
            composable(Screen.Holidays.route) {
                HolidayCalendarScreen(onBack = { navController.safePopBackStack() })
            }
        }

        // Parent Graph
        navigation(startDestination = Screen.ParentDashboard.route, route = "parent_graph") {
            composable(Screen.ParentDashboard.route) {
                ParentPortalScreen(
                    onNavigateToChildDetails = { navController.navigate(Screen.ParentChildDetail.createRoute(it)) },
                    onNavigateToChangePassword = { navController.navigate(Screen.ParentChangePassword.route) },
                    onNavigateToUpdates = { navController.navigate(Screen.AcademyUpdates.route) },
                    onNavigateToHolidays = { navController.navigate(Screen.Holidays.route) },
                    onLogout = {
                        signOutScope.launch {
                            authRepository.signOut()
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable(
                route = Screen.ParentChildDetail.route,
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getString("studentId") ?: return@composable
                ParentChildDetailScreen(
                    studentId = studentId,
                    onBack = { navController.safePopBackStack() },
                    onNavigateToCertificates = {
                        navController.navigate(Screen.ParentChildCertificates.createRoute(studentId))
                    }
                )
            }
            composable(Screen.ParentChangePassword.route) {
                ParentChangePasswordScreen(onBack = { navController.safePopBackStack() })
            }
            composable(
                route = Screen.ParentChildCertificates.route,
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getString("studentId") ?: return@composable
                StudentCertificatesScreen(
                    basePath = "/api/parent/students/$studentId",
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.Holidays.route) {
                HolidayCalendarScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.ParentFeeList.route) {
                FeeListScreen(
                    onInvoiceClick = { feeId ->
                        navController.navigate(Screen.FeeDetail.createRoute(feeId))
                    },
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(
                route = Screen.FeeDetail.route,
                arguments = listOf(navArgument("feeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val feeId = backStackEntry.arguments?.getString("feeId") ?: return@composable
                FeeDetailScreen(
                    feeId = feeId,
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.NotificationCenter.route) {
                NotificationCenterScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.ManageCoaches.route) {
                ManageCoachesScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.Locations.route) {
                LocationsScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.OperationsManagers.route) {
                OperationsManagersScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.Enquiries.route) {
                EnquiriesScreen(
                    onBack = { navController.safePopBackStack() },
                    onAddEnquiry = { navController.navigate(Screen.AddEnquiry.createRoute("")) }
                )
            }
            composable(Screen.StaffAttendance.route) {
                StaffAttendanceScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.AccountsManager.route) {
                AccountsManagerScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.MyAttendance.route) {
                MyAttendanceScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.AcademySettings.route) {
                AcademySettingsScreen(
                    onBack = { navController.safePopBackStack() },
                    onNavigateToSkillManagement = { navController.navigate(Screen.SkillManagement.route) }
                )
            }
            composable(Screen.SkillManagement.route) {
                SkillManagementScreen(
                    onBack = { navController.safePopBackStack() }
                )
            }
            composable(Screen.DropoutPool.route) {
                DropoutPoolScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Feedback.route) {
                FeedbackScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.HelpFaq.route) {
                HelpFaqScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.AcademyUpdates.route) {
                AcademyUpdatesScreen(
                    onBack = { navController.safePopBackStack() },
                    onPublishUpdate = { navController.navigate(Screen.CreateUpdate.createRoute()) },
                    onEditUpdate = { id -> navController.navigate(Screen.CreateUpdate.createRoute(id)) }
                )
            }
            composable(Screen.OwnerPanel.route) {
                OwnerPanelScreen(
                    onBack = { navController.safePopBackStack() },
                    onNavigateToCoaches = { navController.navigate(Screen.ManageCoaches.route) },
                    onNavigateToManagers = { navController.navigate(Screen.OperationsManagers.route) },
                    onNavigateToLocations = { navController.navigate(Screen.Locations.route) },
                    onNavigateToAllStudents = { navController.navigate(Screen.OwnerAllStudents.route) },
                    onNavigateToAllBatches = { navController.navigate(Screen.OwnerAllBatches.route) },
                    onNavigateToAcademyUpdates = { navController.navigate(Screen.AcademyUpdates.route) },
                    onNavigateToFees = { navController.navigate(Screen.FeeList.route) },
                    onNavigateToFeePayments = { navController.navigate(Screen.FeePayments.route) },
                    onNavigateToBilling = { navController.navigate(Screen.Billing.route) },
                    onNavigateToHolidays = { navController.navigate(Screen.Holidays.route) },
                    onNavigateToBatchSignups = { navController.navigate(Screen.BatchSignups.route) },
                    onNavigateToSettings = { navController.navigate(Screen.AttendanceSettings.route) },
                    onNavigateToStaffAttendance = { navController.navigate(Screen.StaffAttendance.route) }
                )
            }
            composable(Screen.Billing.route) {
                BillingScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Holidays.route) {
                HolidayCalendarScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Subscription.route) {
                SubscriptionScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.TournamentFees.route) {
                TournamentFeesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Tournaments.route) {
                TournamentsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Uniforms.route) {
                UniformsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.FeeLedger.route) {
                FeeLedgerScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.StudentAccounts.route) {
                StudentAccountsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.RegistrationLinks.route) {
                RegistrationLinksScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Courses.route) {
                CoursesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Browse.route) {
                BrowseScreen(
                    onBack = { navController.safePopBackStack() },
                    onOpenStudent = { id -> navController.navigate(Screen.StudentDetail.createRoute(id)) },
                    onOpenBatch = { id -> navController.navigate(Screen.BatchDetail.createRoute(id)) }
                )
            }
            composable(Screen.TrainingSchedules.route) {
                TrainingSchedulesScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Exams.route) {
                ExamsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.BatchSignups.route) {
                BatchSignupsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.AppearanceSettings.route) {
                AppearanceSettingsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.StudentBulkImport.route) {
                StudentBulkImportScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.WhatsAppImport.route) {
                WhatsAppImportScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.TournamentShare.route) {
                TournamentShareScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.Communicator.route) {
                CommunicatorScreen(
                    onBack = { navController.safePopBackStack() },
                    onOpenWhatsAppImport = { navController.navigate(Screen.WhatsAppImport.route) }
                )
            }
            composable(Screen.AttendanceSettings.route) {
                AttendanceSettingsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.BatchSignups.route) {
                BatchSignupsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.FeePayments.route) {
                FeePaymentsScreen(onBack = { navController.safePopBackStack() })
            }
            composable(Screen.OwnerAllBatches.route) {
                OwnerAllBatchesScreen(
                    onBack = { navController.safePopBackStack() },
                    onBatchClick = { batchId -> navController.navigate(Screen.BatchDetail.createRoute(batchId)) }
                )
            }
            composable(Screen.OwnerAllStudents.route) {
                OwnerAllStudentsScreen(
                    onBack = { navController.safePopBackStack() },
                    onStudentClick = { studentId -> navController.navigate(Screen.StudentDetail.createRoute(studentId)) }
                )
            }
            composable(
                route = Screen.CreateUpdate.route,
                arguments = listOf(navArgument("updateId") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                val updateId = backStackEntry.arguments?.getString("updateId")?.takeIf { it.isNotBlank() }
                CreateUpdateScreen(
                    updateId = updateId,
                    onBack = { navController.safePopBackStack() }
                )
            }
        }
    }
}
