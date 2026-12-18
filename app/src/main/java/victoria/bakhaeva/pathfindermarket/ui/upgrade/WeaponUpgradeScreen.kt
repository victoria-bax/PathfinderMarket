package victoria.bakhaeva.pathfindermarket.ui.upgrade

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import victoria.bakhaeva.pathfindermarket.R
import victoria.bakhaeva.pathfindermarket.domain.dictionaries.WeaponBonusPrice
import victoria.bakhaeva.pathfindermarket.domain.model.ProficientAlias
import victoria.bakhaeva.pathfindermarket.domain.model.ProficientCategory
import victoria.bakhaeva.pathfindermarket.domain.model.RangeAlias
import victoria.bakhaeva.pathfindermarket.domain.model.RangeCategory
import victoria.bakhaeva.pathfindermarket.domain.model.Weapon
import victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.WeaponUpgradeState
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.WeaponUpgradeViewModel
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.availableEnhancements
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.countAttackBonus
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.countSum
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.mastercraftCost
import victoria.bakhaeva.pathfindermarket.ui.UiStateContent
import victoria.bakhaeva.pathfindermarket.ui.common.Padding
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.pricedAbilities
import victoria.bakhaeva.pathfindermarket.ui.common.components.PriceText
import victoria.bakhaeva.pathfindermarket.ui.common.components.PriceTextState
import victoria.bakhaeva.pathfindermarket.ui.common.components.TextCheckBox
import victoria.bakhaeva.pathfindermarket.ui.common.formatCost
import victoria.bakhaeva.pathfindermarket.ui.theme.Gold
import victoria.bakhaeva.pathfindermarket.ui.theme.PreviewDark
import victoria.bakhaeva.pathfindermarket.ui.theme.PreviewLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WeaponUpgradeScreen(
    modifier: Modifier = Modifier,
    viewModel: WeaponUpgradeViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    onAddAbilityClick: (String) -> Unit,
) {
    UiStateContent(
        state = viewModel.uiState.collectAsState().value,
        modifier = modifier,
        success = { state ->
            WeaponUpgradeContent(
                state = state,
                modifier = modifier,
                onBackClick = onBackClick,
                onAddAbilityClick = onAddAbilityClick,
                onRemoveAbilityClick = viewModel::removeAbility,
                onMasterworkChange = viewModel::onMasterworkChange,
                onImprovementClicked = viewModel::onImprovementClicked,
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeaponUpgradeContent(
    state: WeaponUpgradeState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onAddAbilityClick: (String) -> Unit,
    onRemoveAbilityClick: (WeaponAbility) -> Unit = {},
    onMasterworkChange: (Boolean) -> Unit,
    onImprovementClicked: (Int) -> Unit,
) {
    var openImprovementsDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize(),
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background),
                title = {
                    Text(state.weapon.name)
                },
                navigationIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = "",
                        modifier = Modifier
                            .clickable { onBackClick() }
                            .padding(Padding.small),
                    )
                },
            )
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier.padding(paddingValues)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = Padding.medium,
                    verticalArrangement = Arrangement.spacedBy(Padding.smallDp),
                ) {
                    item {
                        PriceText(
                            PriceTextState(
                                label = "Сумма: ",
                                value = state.countSum().formatCost(),
                                labelStyle = MaterialTheme.typography.titleLarge,
                                valueStyle = MaterialTheme.typography.titleLarge,
                            )
                        )
                    }

                    state.countAttackBonus().takeIf { it > 0 }?.let { attackBonus ->
                        item {
                            Text(
                                text = stringResource(R.string.label_attack_bonus, attackBonus),
                            )
                        }
                    }

                    item {
                        PriceText(
                            PriceTextState(
                                label = "Базовая цена: ",
                                value = state.weapon.cost.formatCost(),
                                labelStyle = MaterialTheme.typography.bodyMedium,
                                valueStyle = MaterialTheme.typography.titleMedium,
                            )
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Padding.smallVertical),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextCheckBox(
                                isChecked = state.isMasterwork,
                                onCheckedChange = onMasterworkChange,
                                text = stringResource(R.string.masterwork),
                                modifier = Modifier.weight(1f),
                            )
                            if (state.isMasterwork) {
                                Text(
                                    textAlign = TextAlign.End,
                                    text = state.mastercraftCost().formatCost(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Gold,
                                )
                            }
                        }
                    }

                    if (state.isMasterwork) {
                        if (state.improvements > 0) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { openImprovementsDialog = true },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(
                                            R.string.label_attack_bonus_value,
                                            state.improvements
                                        )
                                    )
                                    Text(
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                        text = WeaponBonusPrice.prices[state.improvements].formatCost(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Gold,
                                    )
                                }
                            }
                        }
                        item {
                            if (state.improvements == 0) {
                                Button(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { openImprovementsDialog = true }
                                ) {
                                    Text(text = stringResource(R.string.add_bonus))
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(Padding.smallDp)) {
                                    Button(
                                        modifier = Modifier.weight(1f),
                                        onClick = { openImprovementsDialog = true }
                                    ) {
                                        Text(text = stringResource(R.string.change_bonus))
                                    }
                                    Button(
                                        modifier = Modifier.weight(1f),
                                        onClick = { onImprovementClicked(0) }
                                    ) {
                                        Text(text = stringResource(R.string.remove_bonus))
                                    }
                                }
                            }
                        }
                    }

                    if (state.improvements > 0) {
                            items(state.pricedAbilities()) { (ability, price) ->
                                Column(verticalArrangement = Arrangement.spacedBy(Padding.smallDp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = ability.name,
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            textAlign = TextAlign.End,
                                            text = price.formatCost(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Gold,
                                        )
                                        IconButton(onClick = { onRemoveAbilityClick(ability) }) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_close),
                                                contentDescription = stringResource(R.string.remove_enchantment, ability.name),
                                            )
                                        }
                                    }
                                    Text(
                                        text = AnnotatedString.fromHtml(ability.description),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        item {
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onAddAbilityClick(state.weapon.rangeCategory.alias.value)
                                }
                            ) {
                                Text(stringResource(R.string.add_enchantment))
                            }
                        }
                    }
                }
                if (openImprovementsDialog) {
                    ImprovementsDialog(
                        state = ImprovementsUiState(
                            selectedImprovement = state.improvements,
                            improvements = state.availableEnhancements().toList(),
                        ),
                        onImprovementClicked = onImprovementClicked,
                        onDismiss = {
                            openImprovementsDialog = false
                        }
                    )
                }
            }
        }
    )
}

private val previewWeapon = Weapon(
    alias = "longsword",
    name = "Длинный меч",
    cost = 1500,
    proficientCategory = ProficientCategory(name = "Воинское", alias = ProficientAlias.MARTIAL),
    rangeCategory = RangeCategory(name = "Ближний бой", alias = RangeAlias.MELEE),
)

private val previewAbility = WeaponAbility(
    alias = "flaming",
    name = "Пылающий",
    engName = "Flaming",
    aura = "Слабая эвокация",
    cl = 10,
    bonusPrice = 1,
    moneyPrice = null,
    description = "<p>При активации оружие окутывается пламенем и наносит дополнительно 1d6 урона огнём.</p>",
    constructionRequirements = "Craft Magic Arms and Armor, fireball",
)

@Composable
@Preview
private fun PreviewWeaponUpgradeBaseDark() {
    PreviewDark {
        WeaponUpgradeContent(
            state = WeaponUpgradeState(
                weapon = previewWeapon,
                isMasterwork = false,
                abilities = emptyList(),
                improvements = 0,
            ),
            onBackClick = {},
            onAddAbilityClick = {},
            onMasterworkChange = {},
            onImprovementClicked = {},
        )
    }
}

@Composable
@Preview
private fun PreviewWeaponUpgradeBaseLight() {
    PreviewLight {
        WeaponUpgradeContent(
            state = WeaponUpgradeState(
                weapon = previewWeapon,
                isMasterwork = false,
                abilities = emptyList(),
                improvements = 0,
            ),
            onBackClick = {},
            onAddAbilityClick = {},
            onMasterworkChange = {},
            onImprovementClicked = {},
        )
    }
}

@Composable
@Preview
private fun PreviewWeaponUpgradeEnchantedDark() {
    PreviewDark {
        WeaponUpgradeContent(
            state = WeaponUpgradeState(
                weapon = previewWeapon,
                isMasterwork = true,
                abilities = listOf(previewAbility),
                improvements = 2,
            ),
            onBackClick = {},
            onAddAbilityClick = {},
            onMasterworkChange = {},
            onImprovementClicked = {},
        )
    }
}

@Composable
@Preview
private fun PreviewWeaponUpgradeEnchantedLight() {
    PreviewLight {
        WeaponUpgradeContent(
            state = WeaponUpgradeState(
                weapon = previewWeapon,
                isMasterwork = true,
                abilities = listOf(previewAbility),
                improvements = 2,
            ),
            onBackClick = {},
            onAddAbilityClick = {},
            onMasterworkChange = {},
            onImprovementClicked = {},
        )
    }
}
