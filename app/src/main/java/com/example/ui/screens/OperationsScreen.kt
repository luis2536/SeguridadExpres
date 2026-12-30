package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppStrings
import com.example.ui.screens.ops.DispatchModulePanel
import com.example.ui.screens.ops.HumanHealthModulePanel
import com.example.ui.screens.ops.MaterialsExitModulePanel
import com.example.ui.screens.ops.SupplyReceiptModulePanel
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel

@Composable
fun OperationsScreen(
    state: FrioCarnesUiState,
    strings: AppStrings,
    viewModel: FrioCarnesViewModel
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf(
        strings.opTabDispatch,
        strings.opTabMaterials,
        strings.opTabSupplies,
        strings.opTabHumanHealth
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = SurfacePanel,
            contentColor = CryoCyan,
            edgePadding = 12.dp
        ) {
            subTabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    text = {
                        Text(
                            text = label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selectedSubTab == idx) CryoCyan else TextMuted
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ops_subtab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                when (selectedSubTab) {
                    0 -> DispatchModulePanel(state, strings, viewModel)
                    1 -> MaterialsExitModulePanel(state, viewModel)
                    2 -> SupplyReceiptModulePanel(state, viewModel)
                    else -> HumanHealthModulePanel(state, viewModel)
                }
            }
        }
    }
}
