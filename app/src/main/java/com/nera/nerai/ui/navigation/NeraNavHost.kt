package com.nera.nerai.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.nera.nerai.ui.screens.*
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.*

@Composable
fun NeraNavHost(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    researchViewModel: ResearchViewModel,
    reportViewModel: ReportViewModel,
    sentryTraceViewModel: SentryTraceViewModel = SentryTraceViewModel(),
    readinessCalculatorViewModel: ReadinessCalculatorViewModel = ReadinessCalculatorViewModel(),
    energySimViewModel: EnergySimViewModel = EnergySimViewModel(),
    regulatoryChecklistViewModel: RegulatoryChecklistViewModel = RegulatoryChecklistViewModel(),
    diagramInspectorViewModel: DiagramInspectorViewModel = DiagramInspectorViewModel(),
    lcoeCalculatorViewModel: LcoeCalculatorViewModel = LcoeCalculatorViewModel(),
    haleuTrackerViewModel: HaleuTrackerViewModel = HaleuTrackerViewModel(),
    peerReviewMatrixViewModel: PeerReviewMatrixViewModel = PeerReviewMatrixViewModel(),
    translatorViewModel: TranslatorViewModel = TranslatorViewModel(),
    decommissioningViewModel: DecommissioningViewModel = DecommissioningViewModel(),
    faultSimulatorViewModel: FaultSimulatorViewModel = FaultSimulatorViewModel(),
    safeguardsAssessmentViewModel: SafeguardsAssessmentViewModel = SafeguardsAssessmentViewModel(),
    citationGraphViewModel: CitationGraphViewModel = CitationGraphViewModel(),
    patentSearchViewModel: PatentSearchViewModel = PatentSearchViewModel(),
    coreKineticsViewModel: CoreKineticsViewModel = CoreKineticsViewModel(),
    cacheAnalyticsViewModel: CacheAnalyticsViewModel = CacheAnalyticsViewModel(),
    gapAnalysisViewModel: GapAnalysisViewModel = GapAnalysisViewModel(),
    accidentEstimatorViewModel: AccidentEstimatorViewModel = AccidentEstimatorViewModel(),
    refuelingSchedulerViewModel: RefuelingSchedulerViewModel = RefuelingSchedulerViewModel(),
    financingToolViewModel: FinancingToolViewModel = FinancingToolViewModel(),
    powerPeakingViewModel: PowerPeakingViewModel = PowerPeakingViewModel(),
    discrepancyResolverViewModel: DiscrepancyResolverViewModel = DiscrepancyResolverViewModel(),
    encryptedVaultViewModel: EncryptedVaultViewModel = EncryptedVaultViewModel(),
    replayAnalyticsViewModel: ReplayAnalyticsViewModel = ReplayAnalyticsViewModel(),
    tokenHeatmapViewModel: TokenHeatmapViewModel = TokenHeatmapViewModel(),
    cogenerationViewModel: CogenerationViewModel = CogenerationViewModel(),
    licensingPredictorViewModel: LicensingPredictorViewModel = LicensingPredictorViewModel(),
    microreactorViewModel: MicroreactorViewModel = MicroreactorViewModel(),
    decayHeatViewModel: DecayHeatViewModel = DecayHeatViewModel(),
    supplyChainViewModel: SupplyChainViewModel = SupplyChainViewModel(),
    cyberSecurityViewModel: CyberSecurityViewModel = CyberSecurityViewModel(),
    loadFollowingViewModel: LoadFollowingViewModel = LoadFollowingViewModel(),
    dataCenterToolViewModel: DataCenterToolViewModel = DataCenterToolViewModel(),
    sarGeneratorViewModel: SarGeneratorViewModel = SarGeneratorViewModel(),
    fnppViewModel: FnppViewModel = FnppViewModel(),
    subchannelViewModel: SubchannelViewModel = SubchannelViewModel(),
    transmutationViewModel: TransmutationViewModel = TransmutationViewModel(),
    embrittlementViewModel: EmbrittlementViewModel = EmbrittlementViewModel(),
    sessionDiffViewModel: SessionDiffViewModel = SessionDiffViewModel()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == Screen.Home.route || currentRoute == Screen.SentryTrace.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceDark,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == Screen.Home.route,
                        onClick = {
                            if (currentRoute != Screen.Home.route) {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Science, contentDescription = "Research Workspace") },
                        label = { Text("Workspace") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AtomicCyan,
                            selectedTextColor = AtomicCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = DarkBackground
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == Screen.SentryTrace.route,
                        onClick = {
                            if (currentRoute != Screen.SentryTrace.route) {
                                navController.navigate(Screen.SentryTrace.route)
                            }
                        },
                        icon = { Icon(Icons.Default.Analytics, contentDescription = "Sentry Agent Traces") },
                        label = { Text("Sentry Traces") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AtomicCyan,
                            selectedTextColor = AtomicCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = DarkBackground
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    researchViewModel = researchViewModel,
                    onNavigateToCreate = {
                        navController.navigate(Screen.CreateResearch.route)
                    },
                    onNavigateToComparison = {
                        navController.navigate(Screen.ResearchComparison.route)
                    },
                    onSessionClick = { uuid ->
                        navController.navigate(Screen.ResearchDetail.createRoute(uuid))
                    },
                    onNavigateToReadinessCalculator = {
                        navController.navigate(Screen.ReadinessCalculator.route)
                    },
                    onNavigateToSmrExplorer = {
                        navController.navigate(Screen.SmrExplorer.route)
                    },
                    onNavigateToEnergySim = {
                        navController.navigate(Screen.EnergySim.route)
                    },
                    onNavigateToRegulatoryChecklist = {
                        navController.navigate(Screen.RegulatoryChecklist.route)
                    },
                    onNavigateToDiagramInspector = {
                        navController.navigate(Screen.DiagramInspector.route)
                    },
                    onNavigateToLcoeCalculator = {
                        navController.navigate(Screen.LcoeCalculator.route)
                    },
                    onNavigateToHaleuTracker = {
                        navController.navigate(Screen.HaleuTracker.route)
                    },
                    onNavigateToPeerReviewMatrix = {
                        navController.navigate(Screen.PeerReviewMatrix.route)
                    },
                    onNavigateToTranslator = {
                        navController.navigate(Screen.Translator.route)
                    },
                    onNavigateToDecommissioning = {
                        navController.navigate(Screen.Decommissioning.route)
                    },
                    onNavigateToFaultSimulator = {
                        navController.navigate(Screen.FaultSimulator.route)
                    },
                    onNavigateToSafeguardsAssessment = {
                        navController.navigate(Screen.SafeguardsAssessment.route)
                    },
                    onNavigateToScenarioBrief = {
                        navController.navigate(Screen.ScenarioBrief.route)
                    },
                    onNavigateToSourceLibrary = {
                        navController.navigate(Screen.SourceLibrary.route)
                    },
                    onNavigateToCitationGraph = {
                        navController.navigate(Screen.CitationGraph.route)
                    },
                    onNavigateToPatentSearch = {
                        navController.navigate(Screen.PatentSearch.route)
                    },
                    onNavigateToCoreKinetics = {
                        navController.navigate(Screen.CoreKinetics.route)
                    },
                    onNavigateToCacheAnalytics = {
                        navController.navigate(Screen.CacheAnalytics.route)
                    },
                    onNavigateToGapAnalysis = {
                        navController.navigate(Screen.GapAnalysis.route)
                    },
                    onNavigateToAccidentEstimator = {
                        navController.navigate(Screen.AccidentEstimator.route)
                    },
                    onNavigateToRefuelingScheduler = {
                        navController.navigate(Screen.RefuelingScheduler.route)
                    },
                    onNavigateToFinancingTool = {
                        navController.navigate(Screen.FinancingTool.route)
                    },
                    onNavigateToPowerPeaking = {
                        navController.navigate(Screen.PowerPeaking.route)
                    },
                    onNavigateToDiscrepancyResolver = {
                        navController.navigate(Screen.DiscrepancyResolver.route)
                    },
                    onNavigateToEncryptedVault = {
                        navController.navigate(Screen.EncryptedVault.route)
                    },
                    onNavigateToReplayAnalytics = {
                        navController.navigate(Screen.ReplayAnalytics.route)
                    },
                    onNavigateToTokenHeatmap = {
                        navController.navigate(Screen.TokenHeatmap.route)
                    },
                    onNavigateToCogeneration = {
                        navController.navigate(Screen.Cogeneration.route)
                    },
                    onNavigateToLicensingPredictor = {
                        navController.navigate(Screen.LicensingPredictor.route)
                    },
                    onNavigateToMicroreactor = {
                        navController.navigate(Screen.Microreactor.route)
                    },
                    onNavigateToDecayHeat = {
                        navController.navigate(Screen.DecayHeat.route)
                    },
                    onNavigateToSupplyChain = {
                        navController.navigate(Screen.SupplyChain.route)
                    },
                    onNavigateToCyberSecurity = {
                        navController.navigate(Screen.CyberSecurity.route)
                    },
                    onNavigateToLoadFollowing = {
                        navController.navigate(Screen.LoadFollowing.route)
                    },
                    onNavigateToDataCenterTool = {
                        navController.navigate(Screen.DataCenterTool.route)
                    },
                    onNavigateToSarGenerator = {
                        navController.navigate(Screen.SarGenerator.route)
                    },
                    onNavigateToFnpp = {
                        navController.navigate(Screen.Fnpp.route)
                    },
                    onNavigateToSubchannel = {
                        navController.navigate(Screen.Subchannel.route)
                    },
                    onNavigateToTransmutation = {
                        navController.navigate(Screen.Transmutation.route)
                    },
                    onNavigateToEmbrittlement = {
                        navController.navigate(Screen.Embrittlement.route)
                    },
                    onNavigateToSessionDiff = {
                        navController.navigate(Screen.SessionDiff.route)
                    }
                )
            }

            composable(Screen.SentryTrace.route) {
                SentryTraceScreen(
                    sentryTraceViewModel = sentryTraceViewModel
                )
            }

            composable(Screen.ResearchComparison.route) {
                ResearchComparisonScreen(
                    researchViewModel = researchViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.EvidenceGraph.route) {
                EvidenceGraphScreen(
                    researchViewModel = researchViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ScenarioBrief.route) {
                ScenarioBriefScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SourceLibrary.route) {
                SourceLibraryScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ReadinessCalculator.route) {
                ReadinessCalculatorScreen(
                    viewModel = readinessCalculatorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SmrExplorer.route) {
                SmrExplorerScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.EnergySim.route) {
                EnergySimScreen(
                    viewModel = energySimViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.RegulatoryChecklist.route) {
                RegulatoryChecklistScreen(
                    viewModel = regulatoryChecklistViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.DiagramInspector.route) {
                DiagramInspectorScreen(
                    viewModel = diagramInspectorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.LcoeCalculator.route) {
                LcoeCalculatorScreen(
                    viewModel = lcoeCalculatorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.HaleuTracker.route) {
                HaleuTrackerScreen(
                    viewModel = haleuTrackerViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.PeerReviewMatrix.route) {
                PeerReviewMatrixScreen(
                    viewModel = peerReviewMatrixViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Translator.route) {
                TranslatorScreen(
                    viewModel = translatorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Decommissioning.route) {
                DecommissioningScreen(
                    viewModel = decommissioningViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.FaultSimulator.route) {
                FaultSimulatorScreen(
                    viewModel = faultSimulatorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SafeguardsAssessment.route) {
                SafeguardsAssessmentScreen(
                    viewModel = safeguardsAssessmentViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CitationGraph.route) {
                CitationGraphScreen(
                    viewModel = citationGraphViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.PatentSearch.route) {
                PatentSearchScreen(
                    viewModel = patentSearchViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CoreKinetics.route) {
                CoreKineticsScreen(
                    viewModel = coreKineticsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CacheAnalytics.route) {
                CacheAnalyticsScreen(
                    viewModel = cacheAnalyticsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.GapAnalysis.route) {
                GapAnalysisScreen(
                    viewModel = gapAnalysisViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AccidentEstimator.route) {
                AccidentEstimatorScreen(
                    viewModel = accidentEstimatorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.RefuelingScheduler.route) {
                RefuelingSchedulerScreen(
                    viewModel = refuelingSchedulerViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.FinancingTool.route) {
                FinancingToolScreen(
                    viewModel = financingToolViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.PowerPeaking.route) {
                PowerPeakingScreen(
                    viewModel = powerPeakingViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.DiscrepancyResolver.route) {
                DiscrepancyResolverScreen(
                    viewModel = discrepancyResolverViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.EncryptedVault.route) {
                EncryptedVaultScreen(
                    viewModel = encryptedVaultViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ReplayAnalytics.route) {
                ReplayAnalyticsScreen(
                    viewModel = replayAnalyticsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TokenHeatmap.route) {
                TokenHeatmapScreen(
                    viewModel = tokenHeatmapViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Cogeneration.route) {
                CogenerationScreen(
                    viewModel = cogenerationViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.LicensingPredictor.route) {
                LicensingPredictorScreen(
                    viewModel = licensingPredictorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Microreactor.route) {
                MicroreactorScreen(
                    viewModel = microreactorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.DecayHeat.route) {
                DecayHeatScreen(
                    viewModel = decayHeatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SupplyChain.route) {
                SupplyChainScreen(
                    viewModel = supplyChainViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CyberSecurity.route) {
                CyberSecurityScreen(
                    viewModel = cyberSecurityViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.LoadFollowing.route) {
                LoadFollowingScreen(
                    viewModel = loadFollowingViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.DataCenterTool.route) {
                DataCenterToolScreen(
                    viewModel = dataCenterToolViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SarGenerator.route) {
                SarGeneratorScreen(
                    viewModel = sarGeneratorViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Fnpp.route) {
                FnppScreen(
                    viewModel = fnppViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Subchannel.route) {
                SubchannelScreen(
                    viewModel = subchannelViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Transmutation.route) {
                TransmutationScreen(
                    viewModel = transmutationViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Embrittlement.route) {
                EmbrittlementScreen(
                    viewModel = embrittlementViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SessionDiff.route) {
                SessionDiffScreen(
                    viewModel = sessionDiffViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CreateResearch.route) {
                CreateResearchScreen(
                    researchViewModel = researchViewModel,
                    onBack = { navController.popBackStack() },
                    onCreated = { uuid ->
                        navController.navigate(Screen.ResearchDetail.createRoute(uuid)) {
                            popUpTo(Screen.CreateResearch.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.ResearchDetail.route,
                arguments = listOf(navArgument("uuid") { type = NavType.StringType })
            ) { backStackEntry ->
                val uuid = backStackEntry.arguments?.getString("uuid") ?: ""
                ResearchDetailScreen(
                    sessionUuid = uuid,
                    researchViewModel = researchViewModel,
                    onBack = { navController.popBackStack() },
                    onViewReport = { reportUuid ->
                        navController.navigate(Screen.ReportDetail.createRoute(reportUuid))
                    },
                    onViewEvidenceGraph = { navController.navigate(Screen.EvidenceGraph.route) }
                )
            }

            composable(
                route = Screen.ReportDetail.route,
                arguments = listOf(navArgument("uuid") { type = NavType.StringType })
            ) { backStackEntry ->
                val uuid = backStackEntry.arguments?.getString("uuid") ?: ""
                ReportDetailScreen(
                    reportUuid = uuid,
                    reportViewModel = reportViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
