package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.TembezaConfig
import com.example.core.formatKes
import com.example.integrations.IntegrationState
import com.example.integrations.KenyanIntegrationsCatalog
import com.example.model.AuditLog
import com.example.model.CourierShipment
import com.example.model.FoodOrder
import com.example.model.Merchant
import com.example.model.ParcelOrder
import com.example.model.PaymentRecord
import com.example.model.PricingRule
import com.example.model.Promotion
import com.example.model.RideRequest
import com.example.model.RiderProfile
import com.example.model.SupportTicket
import com.example.model.UiState
import com.example.model.UserAccount
import com.example.model.WithdrawalRequest
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.MpesaGreenContainer
import com.example.ui.theme.TembezaRed
import com.example.ui.theme.TembezaRedContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

private enum class AdminTab(val label: String) {
    OVERVIEW("Overview"),
    USERS("Users"),
    RIDERS("Riders & Taxi"),
    STORES("Stores"),
    ORDERS("Orders"),
    FINANCE("Finance"),
    PRICING("Pricing & Promos"),
    SUPPORT("Support"),
    CONFIG("Config")
}

@Composable
fun AdminAndIntegrationsScreen(
    adminUsersState: UiState<List<UserAccount>>?,
    adminRidersState: UiState<List<RiderProfile>>?,
    adminMerchantsState: UiState<List<Merchant>>?,
    adminRidesState: UiState<List<RideRequest>>?,
    adminFoodOrdersState: UiState<List<FoodOrder>>?,
    adminParcelsState: UiState<List<ParcelOrder>>?,
    adminCouriersState: UiState<List<CourierShipment>>?,
    adminTicketsState: UiState<List<SupportTicket>>?,
    adminWithdrawalsState: UiState<List<WithdrawalRequest>>?,
    adminPaymentsState: UiState<List<PaymentRecord>>?,
    adminAuditLogsState: UiState<List<AuditLog>>?,
    pricingRules: List<PricingRule>,
    promotions: List<Promotion>,
    onInitializeMarketplace: () -> Unit,
    onUpdateUserStatus: (targetUid: String, status: String) -> Unit,
    onGrantRole: (targetUid: String, roleKey: String) -> Unit,
    onApproveRider: (riderId: String, approve: Boolean) -> Unit,
    onToggleRiderOnline: (riderId: String, online: Boolean) -> Unit,
    onUpdateMerchant: (merchantId: String, status: String, storeOpen: Boolean) -> Unit,
    onUpdateRideStatus: (rideId: String, status: String) -> Unit,
    onUpdateFoodStatus: (orderId: String, status: String) -> Unit,
    onUpdateParcelStatus: (parcelId: String, status: String) -> Unit,
    onUpdateCourierStatus: (shipmentId: String, status: String) -> Unit,
    onUpdatePaymentStatus: (paymentId: String, status: String) -> Unit,
    onUpdateWithdrawalStatus: (requestId: String, status: String) -> Unit,
    onUpdateTicketStatus: (ticketId: String, status: String) -> Unit,
    onSavePricingRule: (
        serviceType: String, baseFare: Long, perKm: Long, minFare: Long,
        peak: Double, comm: Double, cancelFee: Long
    ) -> Unit,
    onCreatePromo: (code: String, title: String, discountKes: Long, minOrderKes: Long) -> Unit,
    onTogglePromo: (code: String, active: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }

    val users = (adminUsersState as? UiState.Success)?.data.orEmpty()
    val riders = (adminRidersState as? UiState.Success)?.data.orEmpty()
    val merchants = (adminMerchantsState as? UiState.Success)?.data.orEmpty()
    val rides = (adminRidesState as? UiState.Success)?.data.orEmpty()
    val foodOrders = (adminFoodOrdersState as? UiState.Success)?.data.orEmpty()
    val parcels = (adminParcelsState as? UiState.Success)?.data.orEmpty()
    val couriers = (adminCouriersState as? UiState.Success)?.data.orEmpty()
    val tickets = (adminTicketsState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (adminWithdrawalsState as? UiState.Success)?.data.orEmpty()
    val payments = (adminPaymentsState as? UiState.Success)?.data.orEmpty()
    val auditLogs = (adminAuditLogsState as? UiState.Success)?.data.orEmpty()

    var selectedService by remember { mutableStateOf("boda_ride") }
    val activeRule = pricingRules.firstOrNull { it.serviceType == selectedService }
    var baseFare by remember(selectedService, activeRule) { mutableStateOf((activeRule?.baseFareKes ?: 80L).toString()) }
    var perKm by remember(selectedService, activeRule) { mutableStateOf((activeRule?.perKmKes ?: 35L).toString()) }
    var minFare by remember(selectedService, activeRule) { mutableStateOf((activeRule?.minimumFareKes ?: 120L).toString()) }
    var peakMult by remember(selectedService, activeRule) { mutableStateOf((activeRule?.peakMultiplier ?: 1.0).toString()) }
    var commPct by remember(selectedService, activeRule) { mutableStateOf((activeRule?.platformCommissionPct ?: 15.0).toString()) }

    var promoCode by remember { mutableStateOf("CHAP50") }
    var promoTitle by remember { mutableStateOf("KES 50 off Nairobi rides") }
    var promoDiscount by remember { mutableStateOf("50") }

    Scaffold(
        topBar = {
            TembezaModuleTopBar(
                title = "Admin Control Center",
                subtitle = "${TembezaConfig.DEFAULT_CONTACT_EMAIL} • ${TembezaConfig.DEFAULT_CONTACT_PHONE}",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AdminTab.entries) { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (activeTab) {
                AdminTab.OVERVIEW -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminKpiCard("Users", users.size.toString(), Modifier.weight(1f))
                            AdminKpiCard("Riders", riders.size.toString(), Modifier.weight(1f))
                            AdminKpiCard("Stores", merchants.size.toString(), Modifier.weight(1f))
                            AdminKpiCard("Orders", (rides.size + foodOrders.size + parcels.size + couriers.size).toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminKpiCard("Boda", riders.count { it.vehicleType == "boda" }.toString(), Modifier.weight(1f))
                            AdminKpiCard("Taxi", riders.count { it.vehicleType == "car" }.toString(), Modifier.weight(1f))
                            AdminKpiCard("Tickets", tickets.count { it.status == "open" }.toString(), Modifier.weight(1f))
                            AdminKpiCard("Payouts", withdrawals.count { it.status == "pending" }.toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Dataset, contentDescription = null, tint = TembezaRed)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Load Full Kenyan Demo Data", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    "Seeds 5 boda boda riders, 3 taxi drivers, 4 restaurants (16 meals), 3 supermarkets/groceries (16 shopping items), 2 ride requests, 1 food order, 3 parcel deliveries, 1 courier shipment, 1 support ticket, pricing rules & 3 promos using ${TembezaConfig.DEFAULT_CONTACT_PHONE} and ${TembezaConfig.DEFAULT_CONTACT_EMAIL}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onInitializeMarketplace,
                                    colors = ButtonDefaults.buttonColors(containerColor = TembezaRed),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_initialize_marketplace_btn")
                                ) { Text("Seed Full Demo Data into Firestore") }
                            }
                        }
                    }
                    item { Text("Recent Immutable Audit Logs (${auditLogs.size})", style = MaterialTheme.typography.titleMedium) }
                    items(auditLogs.take(12), key = { it.id }) { log ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(log.action.uppercase(), style = MaterialTheme.typography.labelLarge, color = TembezaRed)
                                Text(log.summary, style = MaterialTheme.typography.bodySmall)
                                Text("${log.actorEmail} • ${log.targetPath}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                AdminTab.USERS -> {
                    item { Text("Registered Accounts (${users.size})", style = MaterialTheme.typography.titleMedium) }
                    items(users, key = { it.id }) { u ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(u.fullName.ifBlank { "Member" }, style = MaterialTheme.typography.titleSmall)
                                    StatusPill(u.accountStatus)
                                }
                                Text("${u.email} • ${u.phoneNumber} • ${u.city}", style = MaterialTheme.typography.bodySmall)
                                Text("Roles: ${u.approvedRoles.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MpesaGreen)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        OutlinedButton(onClick = { onUpdateUserStatus(u.id, "active") }) { Text("Activate") }
                                    }
                                    item {
                                        OutlinedButton(onClick = { onUpdateUserStatus(u.id, "suspended") }) { Text("Suspend") }
                                    }
                                    item {
                                        OutlinedButton(onClick = { onGrantRole(u.id, "rider") }) { Text("+Rider") }
                                    }
                                    item {
                                        OutlinedButton(onClick = { onGrantRole(u.id, "merchant") }) { Text("+Merchant") }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.RIDERS -> {
                    val bodaRiders = riders.filter { it.vehicleType == "boda" }
                    val taxiDrivers = riders.filter { it.vehicleType == "car" || it.vehicleType == "van" }

                    item { Text("Boda Boda Motorcycle Riders (${bodaRiders.size})", style = MaterialTheme.typography.titleMedium) }
                    items(bodaRiders, key = { it.id }) { r ->
                        AdminRiderCard(r, onApproveRider, onToggleRiderOnline) { launchProtectedDialer(context, r.phoneNumber) }
                    }
                    item { Text("Taxi & Van Drivers (${taxiDrivers.size})", style = MaterialTheme.typography.titleMedium) }
                    items(taxiDrivers, key = { it.id }) { r ->
                        AdminRiderCard(r, onApproveRider, onToggleRiderOnline) { launchProtectedDialer(context, r.phoneNumber) }
                    }
                    if (riders.isEmpty()) {
                        item {
                            Text("No riders yet. Open the Overview tab and tap 'Seed Full Demo Data into Firestore'.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                AdminTab.STORES -> {
                    item { Text("Restaurants, Supermarkets & Groceries (${merchants.size})", style = MaterialTheme.typography.titleMedium) }
                    items(merchants, key = { it.id }) { m ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(m.businessName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    StatusPill(m.verificationStatus)
                                }
                                Text("${m.merchantType.uppercase()} • ${m.category} • ${m.zone}", style = MaterialTheme.typography.bodySmall)
                                Text("Delivery ${formatKes(m.deliveryFeeKes)} • ETA ${m.etaMinutes}m • Rating ${m.rating}", style = MaterialTheme.typography.labelSmall)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onUpdateMerchant(m.id, "approved", m.storeOpen) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
                                    ) { Text("Approve") }
                                    OutlinedButton(onClick = { onUpdateMerchant(m.id, "suspended", false) }) { Text("Suspend") }
                                    Spacer(Modifier.weight(1f))
                                    Text(if (m.storeOpen) "Open" else "Closed", style = MaterialTheme.typography.labelSmall)
                                    Switch(
                                        checked = m.storeOpen,
                                        onCheckedChange = { onUpdateMerchant(m.id, m.verificationStatus, it) }
                                    )
                                }
                            }
                        }
                    }
                }

                AdminTab.ORDERS -> {
                    item { Text("Rides (${rides.size})", style = MaterialTheme.typography.titleMedium) }
                    items(rides, key = { "r_${it.id}" }) { r ->
                        AdminOrderCard(
                            title = "${r.vehicleType.uppercase()} • ${formatKes(r.estimatedFareKes)}",
                            subtitle = "${r.pickupAddress} -> ${r.destinationAddress}",
                            status = r.status,
                            actions = listOf("matched" to "Match", "in_progress" to "Start", "completed" to "Complete", "cancelled" to "Cancel"),
                            onAction = { onUpdateRideStatus(r.id, it) }
                        )
                    }
                    item { Text("Food Orders (${foodOrders.size})", style = MaterialTheme.typography.titleMedium) }
                    items(foodOrders, key = { "f_${it.id}" }) { o ->
                        AdminOrderCard(
                            title = "${o.merchantName} • ${formatKes(o.totalKes)}",
                            subtitle = "${o.itemsSummary} • OTP ${o.otpCode}",
                            status = o.status,
                            actions = listOf("preparing" to "Preparing", "rider_assigned" to "Assign", "delivered" to "Delivered", "cancelled" to "Cancel"),
                            onAction = { onUpdateFoodStatus(o.id, it) }
                        )
                    }
                    item { Text("Parcel Deliveries (${parcels.size})", style = MaterialTheme.typography.titleMedium) }
                    items(parcels, key = { "p_${it.id}" }) { p ->
                        AdminOrderCard(
                            title = "${p.parcelCategory} • ${formatKes(p.estimatedFareKes)}",
                            subtitle = "${p.pickupAddress} -> ${p.destinationAddress} (${p.recipientPhone}) • OTP ${p.deliveryOtp}",
                            status = p.status,
                            actions = listOf("requested" to "Approve", "assigned" to "Assign", "picked_up" to "Picked Up", "delivered" to "Delivered"),
                            onAction = { onUpdateParcelStatus(p.id, it) }
                        )
                    }
                    item { Text("Courier Shipments (${couriers.size})", style = MaterialTheme.typography.titleMedium) }
                    items(couriers, key = { "c_${it.id}" }) { c ->
                        AdminOrderCard(
                            title = "${c.trackingNumber} • ${formatKes(c.estimatedTotalKes)}",
                            subtitle = "${c.businessName} • ${c.stopCount} stop(s)",
                            status = c.status,
                            actions = listOf("assigned" to "Assign", "in_transit" to "In Transit", "delivered" to "Delivered", "cancelled" to "Cancel"),
                            onAction = { onUpdateCourierStatus(c.id, it) }
                        )
                    }
                }

                AdminTab.FINANCE -> {
                    item { Text("Payments & M-Pesa Ledger (${payments.size})", style = MaterialTheme.typography.titleMedium) }
                    items(payments, key = { it.id }) { pay ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${pay.serviceModule.uppercase()} • ${formatKes(pay.amountKes)}", style = MaterialTheme.typography.titleSmall)
                                    StatusPill(pay.status)
                                }
                                Text("${pay.method.uppercase()} • ${pay.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onUpdatePaymentStatus(pay.id, "verified") }, colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)) { Text("Mark Verified") }
                                    OutlinedButton(onClick = { onUpdatePaymentStatus(pay.id, "refunded") }) { Text("Refund") }
                                }
                            }
                        }
                    }
                    item { Text("Rider Withdrawal Requests (${withdrawals.size})", style = MaterialTheme.typography.titleMedium) }
                    items(withdrawals, key = { it.id }) { req ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${req.requesterName} • ${formatKes(req.amountKes)}", style = MaterialTheme.typography.titleSmall)
                                    StatusPill(req.status)
                                }
                                Text("M-Pesa B2C: ${req.mpesaPhone}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onUpdateWithdrawalStatus(req.id, "approved") }) { Text("Approve") }
                                    Button(onClick = { onUpdateWithdrawalStatus(req.id, "disbursed") }, colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)) { Text("Disburse") }
                                    OutlinedButton(onClick = { onUpdateWithdrawalStatus(req.id, "rejected") }) { Text("Reject") }
                                }
                            }
                        }
                    }
                }

                AdminTab.PRICING -> {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("KES Dynamic Pricing & Commission Editor", style = MaterialTheme.typography.titleMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf("boda_ride", "car_ride", "parcel_boda", "courier_logistics")) { svc ->
                                        FilterChip(selected = selectedService == svc, onClick = { selectedService = svc }, label = { Text(svc) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = baseFare, onValueChange = { baseFare = it.filter(Char::isDigit) }, label = { Text("Base KES") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = perKm, onValueChange = { perKm = it.filter(Char::isDigit) }, label = { Text("Per Km KES") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = minFare, onValueChange = { minFare = it.filter(Char::isDigit) }, label = { Text("Min KES") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = peakMult, onValueChange = { peakMult = it }, label = { Text("Peak x") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = commPct, onValueChange = { commPct = it }, label = { Text("Commission %") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Button(
                                    onClick = {
                                        onSavePricingRule(
                                            selectedService,
                                            baseFare.toLongOrNull() ?: 80L,
                                            perKm.toLongOrNull() ?: 35L,
                                            minFare.toLongOrNull() ?: 120L,
                                            peakMult.toDoubleOrNull()?.coerceIn(1.0, 5.0) ?: 1.0,
                                            commPct.toDoubleOrNull()?.coerceIn(0.0, 50.0) ?: 15.0,
                                            50L
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TembezaRed),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Save Pricing Rule & Audit Log") }
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Publish Promotion Code", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = promoCode, onValueChange = { promoCode = it }, label = { Text("Code") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = promoDiscount, onValueChange = { promoDiscount = it.filter(Char::isDigit) }, label = { Text("Off (KES)") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                OutlinedTextField(value = promoTitle, onValueChange = { promoTitle = it }, label = { Text("Promo Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Button(
                                    onClick = { onCreatePromo(promoCode, promoTitle, promoDiscount.toLongOrNull() ?: 50L, 400L) },
                                    enabled = promoCode.trim().length >= 3,
                                    colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Publish Promo") }
                            }
                        }
                    }
                    items(promotions, key = { it.id }) { p ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${p.code} • ${formatKes(p.discountKes)} off", style = MaterialTheme.typography.titleSmall)
                                    Text(p.title, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(checked = p.active, onCheckedChange = { onTogglePromo(p.code, it) })
                            }
                        }
                    }
                }

                AdminTab.SUPPORT -> {
                    item { Text("Support Tickets (${tickets.size})", style = MaterialTheme.typography.titleMedium) }
                    items(tickets, key = { it.id }) { t ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${t.category} • ${t.reporterName}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    StatusPill(t.status)
                                }
                                Text(t.description, style = MaterialTheme.typography.bodySmall)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item { OutlinedButton(onClick = { onUpdateTicketStatus(t.id, "in_review") }) { Text("In Review") } }
                                    item { Button(onClick = { onUpdateTicketStatus(t.id, "resolved") }, colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)) { Text("Resolve") } }
                                    item { OutlinedButton(onClick = { onUpdateTicketStatus(t.id, "escalated") }) { Text("Escalate") } }
                                }
                            }
                        }
                    }
                }

                AdminTab.CONFIG -> {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Operations Contact & Admin Accounts", style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Call, contentDescription = null, tint = MpesaGreen)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Dispatch Phone: ${TembezaConfig.DEFAULT_CONTACT_PHONE}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = TembezaRed)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Support Email: ${TembezaConfig.DEFAULT_CONTACT_EMAIL}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    "Verified Admin Google Accounts: ${TembezaConfig.BOOTSTRAPPED_ADMIN_EMAILS.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    item {
                        Text("External Provider Onboarding & Integration Checklist", style = MaterialTheme.typography.titleMedium)
                    }
                    items(KenyanIntegrationsCatalog.statuses, key = { it.id }) { status ->
                        val (bg, fg) = when (status.state) {
                            IntegrationState.COMPLETED -> MpesaGreenContainer to MpesaGreen
                            IntegrationState.AWAITING_CREDENTIALS -> WarningAmberContainer to WarningAmber
                            IntegrationState.IN_DEVELOPMENT -> InfoBlueContainer to InfoBlue
                            IntegrationState.BLOCKED_EXTERNAL -> TembezaRedContainer to TembezaRed
                        }
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(status.provider, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
                                        Text(
                                            status.state.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = fg,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text("Portal: ${status.portalUrl}", style = MaterialTheme.typography.labelMedium, color = InfoBlue)
                                Text("Required: ${status.requiredCredentials}", style = MaterialTheme.typography.bodySmall)
                                Text(status.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRiderCard(
    rider: RiderProfile,
    onApprove: (String, Boolean) -> Unit,
    onToggleOnline: (String, Boolean) -> Unit,
    onCall: () -> Unit
) {
    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${rider.fullName} • ${rider.plateNumber}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                StatusPill(rider.onboardingStatus)
            }
            Text("${rider.vehicleModel} • ${rider.currentZone} • ${rider.phoneNumber}", style = MaterialTheme.typography.bodySmall)
            Text("Trips: ${rider.completedTrips} • Rating: ${rider.rating} • ${if (rider.online) "ONLINE" else "OFFLINE"}", style = MaterialTheme.typography.labelSmall, color = if (rider.online) MpesaGreen else MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onApprove(rider.id, true) }, colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)) { Text("Approve") }
                OutlinedButton(onClick = { onApprove(rider.id, false) }) { Text("Suspend") }
                OutlinedButton(onClick = onCall) { Text("Call") }
                Spacer(Modifier.weight(1f))
                Switch(checked = rider.online, onCheckedChange = { onToggleOnline(rider.id, it) })
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    title: String,
    subtitle: String,
    status: String,
    actions: List<Pair<String, String>>,
    onAction: (String) -> Unit
) {
    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                StatusPill(status)
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(actions) { (key, label) ->
                    OutlinedButton(onClick = { onAction(key) }) { Text(label) }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
