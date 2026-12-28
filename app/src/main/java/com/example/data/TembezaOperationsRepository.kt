package com.example.data

import com.example.core.OperationType
import com.example.core.TembezaConfig
import com.example.core.handleFirestoreError
import com.example.integrations.FareEstimator
import com.example.model.AuditLog
import com.example.model.CourierShipment
import com.example.model.FoodOrder
import com.example.model.GroceryOrder
import com.example.model.Merchant
import com.example.model.ParcelOrder
import com.example.model.PaymentRecord
import com.example.model.RideRequest
import com.example.model.RiderProfile
import com.example.model.ShoppingRequest
import com.example.model.SupportTicket
import com.example.model.UserAccount
import com.example.model.WithdrawalRequest
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TembezaOperationsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    // Rider & Driver streams
    fun observeMyRiderProfile(uid: String): Flow<RiderProfile?> =
        db.collection("rider_profiles").document(uid).snapshots()
            .map { it.toObject(RiderProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAvailableRides(): Flow<List<RideRequest>> =
        db.collection("ride_requests").whereEqualTo("status", "requested").snapshots()
            .map { it.toObjects(RideRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeMyAssignedRides(driverId: String): Flow<List<RideRequest>> =
        db.collection("ride_requests").whereEqualTo("driverId", driverId).snapshots()
            .map { it.toObjects(RideRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeReadyFoodDeliveries(): Flow<List<FoodOrder>> =
        db.collection("food_orders").whereEqualTo("status", "preparing").snapshots()
            .map { it.toObjects(FoodOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAvailableParcels(): Flow<List<ParcelOrder>> =
        db.collection("parcel_orders").whereEqualTo("status", "requested").snapshots()
            .map { it.toObjects(ParcelOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOpenShoppingRequests(): Flow<List<ShoppingRequest>> =
        db.collection("shopping_requests").whereEqualTo("status", "open").snapshots()
            .map { it.toObjects(ShoppingRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAvailableCourierShipments(): Flow<List<CourierShipment>> =
        db.collection("courier_shipments").whereEqualTo("status", "booked").snapshots()
            .map { it.toObjects(CourierShipment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    // Merchant streams
    fun observeMyMerchants(ownerId: String): Flow<List<Merchant>> =
        db.collection("merchants").whereEqualTo("ownerId", ownerId).snapshots()
            .map { it.toObjects(Merchant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeMerchantOrders(ownerId: String): Flow<List<FoodOrder>> =
        db.collection("food_orders").whereEqualTo("merchantOwnerId", ownerId).snapshots()
            .map { it.toObjects(FoodOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    // Admin streams (requires verified bootstrapped admin: agootooz@gmail.com or gimaniart@gmail.com)
    fun observeAllUsers(): Flow<List<UserAccount>> =
        db.collection("users").snapshots()
            .map { it.toObjects(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllRiders(): Flow<List<RiderProfile>> =
        db.collection("rider_profiles").snapshots()
            .map { it.toObjects(RiderProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllMerchantsAdmin(): Flow<List<Merchant>> =
        db.collection("merchants").snapshots()
            .map { it.toObjects(Merchant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllRidesAdmin(): Flow<List<RideRequest>> =
        db.collection("ride_requests").snapshots()
            .map { it.toObjects(RideRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllFoodOrdersAdmin(): Flow<List<FoodOrder>> =
        db.collection("food_orders").snapshots()
            .map { it.toObjects(FoodOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllGroceryOrdersAdmin(): Flow<List<GroceryOrder>> =
        db.collection("grocery_orders").snapshots()
            .map { it.toObjects(GroceryOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllParcelsAdmin(): Flow<List<ParcelOrder>> =
        db.collection("parcel_orders").snapshots()
            .map { it.toObjects(ParcelOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllCourierAdmin(): Flow<List<CourierShipment>> =
        db.collection("courier_shipments").snapshots()
            .map { it.toObjects(CourierShipment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawal_requests").snapshots()
            .map { it.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllSupportTickets(): Flow<List<SupportTicket>> =
        db.collection("support_tickets").snapshots()
            .map { it.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllPayments(): Flow<List<PaymentRecord>> =
        db.collection("payments").snapshots()
            .map { it.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAuditLogs(): Flow<List<AuditLog>> =
        db.collection("audit_logs").snapshots()
            .map { it.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    // Rider onboarding & availability
    suspend fun submitRiderOnboarding(
        fullName: String,
        phoneNumber: String,
        vehicleType: String,
        plateNumber: String,
        vehicleModel: String,
        nationalIdNumber: String,
        drivingLicenceNumber: String,
        insurancePolicy: String,
        nextOfKinName: String,
        nextOfKinPhone: String,
        mpesaPayoutPhone: String,
        currentZone: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(fullName.trim().length >= 2) { "Full name is required." }
        require(plateNumber.trim().length >= 3) { "Vehicle registration plate is required." }
        val payload = mapOf(
            "userId" to uid,
            "fullName" to fullName.trim().take(80),
            "phoneNumber" to phoneNumber.trim().take(24),
            "vehicleType" to vehicleType,
            "plateNumber" to plateNumber.trim().uppercase().take(20),
            "vehicleModel" to vehicleModel.takeIf { it.isNotBlank() }?.take(60),
            "nationalIdNumber" to nationalIdNumber.takeIf { it.isNotBlank() }?.take(30),
            "drivingLicenceNumber" to drivingLicenceNumber.takeIf { it.isNotBlank() }?.take(30),
            "insurancePolicy" to insurancePolicy.takeIf { it.isNotBlank() }?.take(40),
            "nextOfKinName" to nextOfKinName.takeIf { it.isNotBlank() }?.take(80),
            "nextOfKinPhone" to nextOfKinPhone.takeIf { it.isNotBlank() }?.take(24),
            "mpesaPayoutPhone" to mpesaPayoutPhone.takeIf { it.isNotBlank() }?.take(24),
            "onboardingStatus" to "pending",
            "online" to false,
            "currentZone" to currentZone.take(60),
            "rating" to 5.0,
            "completedTrips" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>

        db.collection("rider_profiles").document(uid).set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "rider_profiles/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    suspend fun toggleRiderOnline(online: Boolean, zone: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("rider_profiles").document(uid).update(
            mapOf(
                "online" to online,
                "currentZone" to zone.take(60),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "rider_profiles/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    suspend fun acceptRide(rideId: String, driverName: String, vehiclePlate: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("ride_requests").document(rideId).update(
            mapOf(
                "driverId" to uid,
                "driverName" to driverName.ifBlank { "Tembeza Driver" }.take(80),
                "vehiclePlate" to vehiclePlate.ifBlank { "KMFA 482Q" }.take(20),
                "status" to "matched",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "ride_requests/$rideId")
        Result.failure(e)
    }

    suspend fun updateRideStatus(rideId: String, newStatus: String): Result<Unit> = try {
        requireUserId()
        val updates = mutableMapOf<String, Any>(
            "status" to newStatus,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (newStatus == "completed") {
            updates["paymentStatus"] = "verified"
        }
        db.collection("ride_requests").document(rideId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "ride_requests/$rideId")
        Result.failure(e)
    }

    suspend fun acceptFoodDelivery(orderId: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("food_orders").document(orderId).update(
            mapOf(
                "riderId" to uid,
                "status" to "rider_assigned",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "food_orders/$orderId")
        Result.failure(e)
    }

    suspend fun acceptParcel(parcelId: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("parcel_orders").document(parcelId).update(
            mapOf(
                "riderId" to uid,
                "status" to "assigned",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "parcel_orders/$parcelId")
        Result.failure(e)
    }

    suspend fun requestRiderWithdrawal(requesterName: String, mpesaPhone: String, amountKes: Long): Result<String> = try {
        val uid = requireUserId()
        require(amountKes in 100L..500000L) { "Withdrawal must be between KES 100 and KES 500,000." }
        val docRef = db.collection("withdrawal_requests").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "requesterName" to requesterName.ifBlank { "Rider" }.take(80),
                "mpesaPhone" to mpesaPhone.trim().take(24),
                "amountKes" to amountKes,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "withdrawal_requests")
        Result.failure(e)
    }

    // Merchant registration & menu operations
    suspend fun registerMerchant(
        businessName: String,
        merchantType: String,
        category: String,
        zone: String,
        openingHours: String,
        deliveryFeeKes: Long,
        etaMinutes: Long
    ): Result<String> = try {
        val uid = requireUserId()
        val isBootstrappedAdmin = TembezaConfig.isVerifiedAdminEmail(
            auth.currentUser?.email,
            auth.currentUser?.isEmailVerified == true
        )
        val docRef = db.collection("merchants").document()
        docRef.set(
            mapOf(
                "ownerId" to uid,
                "businessName" to businessName.trim().take(100),
                "merchantType" to merchantType,
                "category" to category.take(50),
                "zone" to zone.trim().take(60),
                "openingHours" to openingHours.take(60),
                "deliveryFeeKes" to deliveryFeeKes.coerceIn(0L, 5000L),
                "etaMinutes" to etaMinutes.coerceIn(5L, 180L),
                "rating" to 4.8,
                "storeOpen" to true,
                "verificationStatus" to if (isBootstrappedAdmin) "approved" else "pending",
                "commissionRatePct" to 15.0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "merchants")
        Result.failure(e)
    }

    suspend fun addMerchantProduct(
        merchantId: String,
        title: String,
        description: String,
        category: String,
        priceKes: Long,
        stockCount: Long
    ): Result<String> = try {
        val uid = requireUserId()
        val docRef = db.collection("merchants").document(merchantId).collection("products").document()
        docRef.set(
            mapOf(
                "merchantId" to merchantId,
                "ownerId" to uid,
                "title" to title.trim().take(100),
                "description" to description.take(300),
                "category" to category.take(50),
                "priceKes" to priceKes.coerceAtLeast(1L),
                "stockCount" to stockCount.coerceAtLeast(0L),
                "available" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "merchants/$merchantId/products")
        Result.failure(e)
    }

    suspend fun updateMerchantOrderStatus(orderId: String, status: String, prepMinutes: Long): Result<Unit> = try {
        requireUserId()
        db.collection("food_orders").document(orderId).update(
            mapOf(
                "status" to status,
                "prepMinutes" to prepMinutes.coerceIn(5L, 180L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "food_orders/$orderId")
        Result.failure(e)
    }

    // ---- FULL ADMIN MANAGEMENT ACTIONS (with immutable AuditLog) ----

    suspend fun adminUpdateUserAccountStatus(targetUid: String, status: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("users").document(targetUid).update(
            mapOf("accountStatus" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(uid, "user_status_$status", "users/$targetUid", "Admin set user status to $status")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun adminGrantRoleToUser(targetUid: String, roleKey: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("users").document(targetUid).update(
            mapOf(
                "approvedRoles" to FieldValue.arrayUnion(roleKey),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(uid, "grant_role_$roleKey", "users/$targetUid", "Admin granted role $roleKey")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
        Result.failure(e)
    }

    suspend fun adminApproveRider(riderId: String, approve: Boolean): Result<Unit> = try {
        val uid = requireUserId()
        val newStatus = if (approve) "approved" else "suspended"
        db.collection("rider_profiles").document(riderId).update(
            mapOf("onboardingStatus" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        if (approve && !riderId.startsWith("demo_")) {
            db.collection("users").document(riderId).update(
                mapOf(
                    "approvedRoles" to FieldValue.arrayUnion("rider", "driver", "shopper"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        writeAuditLog(uid, "rider_approval_$newStatus", "rider_profiles/$riderId", "Admin set rider status to $newStatus")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "rider_profiles/$riderId")
        Result.failure(e)
    }

    suspend fun adminToggleRiderOnline(riderId: String, online: Boolean): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("rider_profiles").document(riderId).update(
            mapOf("online" to online, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(uid, "rider_online_toggle", "rider_profiles/$riderId", "Admin set rider online=$online")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "rider_profiles/$riderId")
        Result.failure(e)
    }

    suspend fun adminUpdateMerchant(merchantId: String, status: String, storeOpen: Boolean): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("merchants").document(merchantId).update(
            mapOf(
                "verificationStatus" to status,
                "storeOpen" to storeOpen,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(uid, "merchant_update", "merchants/$merchantId", "Admin set merchant status=$status, open=$storeOpen")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "merchants/$merchantId")
        Result.failure(e)
    }

    suspend fun adminUpdateParcelStatus(parcelId: String, status: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("parcel_orders").document(parcelId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(uid, "parcel_status_$status", "parcel_orders/$parcelId", "Admin updated parcel status to $status")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "parcel_orders/$parcelId")
        Result.failure(e)
    }

    suspend fun adminUpdateCourierStatus(shipmentId: String, status: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("courier_shipments").document(shipmentId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(uid, "courier_status_$status", "courier_shipments/$shipmentId", "Admin updated courier status to $status")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "courier_shipments/$shipmentId")
        Result.failure(e)
    }

    suspend fun adminUpdatePaymentStatus(paymentId: String, status: String, mpesaRef: String? = null): Result<Unit> = try {
        val uid = requireUserId()
        val updates = mutableMapOf<String, Any>(
            "status" to status,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!mpesaRef.isNullOrBlank()) {
            updates["mpesaReference"] = mpesaRef.trim().take(60)
        }
        db.collection("payments").document(paymentId).update(updates).await()
        writeAuditLog(uid, "payment_status_$status", "payments/$paymentId", "Admin set payment status=$status")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "payments/$paymentId")
        Result.failure(e)
    }

    suspend fun adminUpdateWithdrawalStatus(requestId: String, status: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("withdrawal_requests").document(requestId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(uid, "withdrawal_$status", "withdrawal_requests/$requestId", "Admin set withdrawal status=$status")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "withdrawal_requests/$requestId")
        Result.failure(e)
    }

    suspend fun adminUpdateTicketStatus(ticketId: String, status: String): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("support_tickets").document(ticketId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(uid, "ticket_$status", "support_tickets/$ticketId", "Admin set ticket status=$status")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "support_tickets/$ticketId")
        Result.failure(e)
    }

    suspend fun adminUpdatePricingRule(
        serviceType: String,
        baseFareKes: Long,
        perKmKes: Long,
        minimumFareKes: Long,
        peakMultiplier: Double,
        commissionPct: Double,
        cancellationFeeKes: Long
    ): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("pricing_rules").document(serviceType).set(
            mapOf(
                "serviceType" to serviceType,
                "baseFareKes" to baseFareKes,
                "perKmKes" to perKmKes,
                "minimumFareKes" to minimumFareKes,
                "peakMultiplier" to peakMultiplier,
                "platformCommissionPct" to commissionPct,
                "cancellationFeeKes" to cancellationFeeKes,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(uid, "update_pricing", "pricing_rules/$serviceType", "Updated $serviceType base=KES $baseFareKes, perKm=KES $perKmKes, peak=${peakMultiplier}x")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "pricing_rules/$serviceType")
        Result.failure(e)
    }

    suspend fun adminCreatePromotion(code: String, title: String, discountKes: Long, minOrderKes: Long): Result<Unit> = try {
        val uid = requireUserId()
        val cleanCode = code.trim().uppercase().take(24)
        db.collection("promotions").document(cleanCode).set(
            mapOf(
                "code" to cleanCode,
                "title" to title.trim().take(120),
                "discountKes" to discountKes.coerceAtLeast(10L),
                "minOrderKes" to minOrderKes.coerceAtLeast(0L),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(uid, "create_promo", "promotions/$cleanCode", "Created promo $cleanCode (KES $discountKes off)")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "promotions/$code")
        Result.failure(e)
    }

    suspend fun adminTogglePromotion(code: String, active: Boolean): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("promotions").document(code).update("active", active).await()
        writeAuditLog(uid, "toggle_promo", "promotions/$code", "Admin set promo $code active=$active")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "promotions/$code")
        Result.failure(e)
    }

    /**
     * Admin-only full Kenyan Demo Data Seeder:
     * Seeds Pricing Rules, Boda Boda Motorcycle Riders, Taxi Drivers, Restaurants + Menus,
     * Supermarkets + Shopping Items, Sample Rides, Food Orders, Parcel Deliveries,
     * Courier Shipments, Support Ticket, and Promotions using +254724017554 & gimaniart@gmail.com.
     */
    suspend fun adminInitializeKenyanMarketplace(): Result<Unit> = try {
        val uid = requireUserId()
        val demoPhone = TembezaConfig.DEFAULT_CONTACT_PHONE
        val demoEmail = TembezaConfig.DEFAULT_CONTACT_EMAIL

        // 1. Dynamic KES Pricing Rules
        for (rule in FareEstimator.defaultRules()) {
            db.collection("pricing_rules").document(rule.id).set(
                mapOf(
                    "serviceType" to rule.serviceType,
                    "baseFareKes" to rule.baseFareKes,
                    "perKmKes" to rule.perKmKes,
                    "minimumFareKes" to rule.minimumFareKes,
                    "peakMultiplier" to rule.peakMultiplier,
                    "platformCommissionPct" to rule.platformCommissionPct,
                    "cancellationFeeKes" to rule.cancellationFeeKes,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        // 2. Demo Boda Boda Motorcycle Riders & Car Taxi Drivers (+254724017554)
        data class DemoRiderSeed(
            val id: String, val name: String, val type: String, val plate: String,
            val model: String, val zone: String, val status: String, val online: Boolean,
            val rating: Double, val trips: Long
        )
        val demoRiders = listOf(
            DemoRiderSeed("demo_boda_1", "Brian Kiprop", "boda", "KMFA 482Q", "Boxer BM 150", "Westlands, Nairobi", "approved", true, 4.9, 312L),
            DemoRiderSeed("demo_boda_2", "Juma Otieno", "boda", "KMEU 719J", "TVS HLX 150", "Nairobi CBD", "approved", true, 4.8, 245L),
            DemoRiderSeed("demo_boda_3", "Samuel Mwangi", "boda", "KMGB 204K", "Honda Ace 125", "Kilimani, Nairobi", "approved", true, 4.9, 418L),
            DemoRiderSeed("demo_boda_4", "Peter Njoroge", "boda", "KMDR 915M", "Skygo 150", "Kasarani, Nairobi", "approved", false, 4.7, 129L),
            DemoRiderSeed("demo_boda_pending", "Kevin Mutua (Pending KYC)", "boda", "KMHE 661P", "Boxer X125", "South B, Nairobi", "pending", false, 5.0, 0L),
            DemoRiderSeed("demo_taxi_1", "Grace Wanjiru", "car", "KDG 412J", "Toyota Axio (Silver)", "Westlands, Nairobi", "approved", true, 4.9, 524L),
            DemoRiderSeed("demo_taxi_2", "Hassan Abdullahi", "car", "KCX 889P", "Mazda Demio (White)", "JKIA / Mombasa Rd", "approved", true, 4.8, 390L),
            DemoRiderSeed("demo_taxi_3", "Dennis Omondi", "car", "KDH 105T", "Toyota Fielder (Black)", "Karen / Lavington", "approved", true, 4.9, 287L)
        )
        for (r in demoRiders) {
            db.collection("rider_profiles").document(r.id).set(
                mapOf(
                    "userId" to r.id,
                    "fullName" to r.name,
                    "phoneNumber" to demoPhone,
                    "vehicleType" to r.type,
                    "plateNumber" to r.plate,
                    "vehicleModel" to r.model,
                    "nationalIdNumber" to "KE-${(20000000 + r.trips)}",
                    "drivingLicenceNumber" to "NTSA-${r.plate.replace(" ", "")}",
                    "insurancePolicy" to "PSV-KE-2026-${r.id.takeLast(3).uppercase()}",
                    "nextOfKinName" to "Gimani Dispatch Desk",
                    "nextOfKinPhone" to demoPhone,
                    "mpesaPayoutPhone" to demoPhone,
                    "onboardingStatus" to r.status,
                    "online" to r.online,
                    "currentZone" to r.zone,
                    "rating" to r.rating,
                    "completedTrips" to r.trips,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        // 3. Restaurants & Menus + Supermarkets & Kenyan Shopping Items
        data class SeedProduct(val title: String, val desc: String, val cat: String, val price: Long, val stock: Long)
        data class SeedMerchant(
            val id: String, val name: String, val type: String, val category: String,
            val zone: String, val fee: Long, val eta: Long, val rating: Double,
            val products: List<SeedProduct>
        )

        val seedMerchants = listOf(
            SeedMerchant(
                "nyama_mama_westlands", "Nyama Mama Express", "restaurant", "Kenyan & Grill", "Westlands, Nairobi", 150L, 30L, 4.9,
                listOf(
                    SeedProduct("Nyama Choma Platter", "Charcoal-grilled goat ribs with kachumbari & ugali", "Grill", 1150L, 35L),
                    SeedProduct("Pilau & Beef Stew", "Coastal spiced pilau rice with tender beef stew", "Mains", 650L, 45L),
                    SeedProduct("Chapati & Ndengu", "2 layered soft chapatis with coconut green grams", "Mains", 380L, 50L),
                    SeedProduct("Fresh Passion Juice", "Chilled 500ml Kenyan passion juice", "Drinks", 220L, 60L)
                )
            ),
            SeedMerchant(
                "kilimanjaro_cbd", "Kilimanjaro Jamia Kitchen", "restaurant", "Swahili & Somali", "Nairobi CBD", 120L, 25L, 4.8,
                listOf(
                    SeedProduct("Chicken Biryani", "Aromatic Nairobi biryani with raita & kachumbari", "Biryani", 750L, 40L),
                    SeedProduct("Ugali & Tilapia Fry", "Whole Lake Victoria tilapia & sukuma wiki", "Fish", 890L, 25L),
                    SeedProduct("Beef Samosa Trio & Chai", "Crispy spiced beef samosas with Kenyan masala chai", "Snacks", 320L, 80L),
                    SeedProduct("Kuku Choma Quarter", "Flame-grilled chicken with fries & coleslaw", "Grill", 550L, 40L)
                )
            ),
            SeedMerchant(
                "mama_oliech_kilimani", "Mama Oliech Kitchen", "restaurant", "Traditional Kenyan", "Kilimani, Nairobi", 150L, 35L, 4.8,
                listOf(
                    SeedProduct("Full Wet-Fry Tilapia", "Signature Kisumu wet-fry fish with brown ugali", "Fish", 1250L, 20L),
                    SeedProduct("Kienyeji Chicken Stew", "Free-range chicken cooked in rich tomato-onion gravy", "Mains", 980L, 25L),
                    SeedProduct("Managu & Ugali", "Traditional African nightshade greens with soft ugali", "Sides", 340L, 50L),
                    SeedProduct("Mutura Sampler Pack", "Spiced Nairobi street-style mutura with kachumbari", "Grill", 450L, 35L)
                )
            ),
            SeedMerchant(
                "java_house_kileleshwa", "Java House Express", "restaurant", "Cafe & Breakfast", "Kileleshwa, Nairobi", 160L, 25L, 4.7,
                listOf(
                    SeedProduct("Kenyan AA Latte", "Freshly roasted highland espresso with steamed milk", "Coffee", 360L, 90L),
                    SeedProduct("Java Full Breakfast", "Eggs, beef sausage, bacon, toast & home fries", "Breakfast", 920L, 30L),
                    SeedProduct("Chicken Fajita Wrap", "Grilled chicken wrap with guacamole & salsa", "Lunch", 690L, 40L),
                    SeedProduct("Double Choc Muffin", "Baked daily chocolate chip muffin", "Bakery", 290L, 50L)
                )
            ),
            SeedMerchant(
                "naivas_westlands", "Naivas Fresh Market", "supermarket", "Supermarket & Pantry", "Westlands, Nairobi", 120L, 35L, 4.8,
                listOf(
                    SeedProduct("Pembe Maize Meal 2kg", "Fortified Kenyan white sifted maize meal", "Unga & Grains", 195L, 120L),
                    SeedProduct("Brookside Fresh Milk 1L", "Pasteurized whole dairy milk", "Dairy", 145L, 90L),
                    SeedProduct("Keringet Water 5L", "Natural Kenyan highland spring water", "Beverages", 220L, 70L),
                    SeedProduct("Festive White Bread 400g", "Fresh sliced family loaf", "Bakery", 65L, 100L),
                    SeedProduct("Elianto Cooking Oil 2L", "Pure corn oil for frying & cooking", "Cooking Oil", 680L, 55L),
                    SeedProduct("Ketepa Fahari Tea 250g", "Classic Kenyan loose leaf black tea", "Tea & Coffee", 240L, 80L)
                )
            ),
            SeedMerchant(
                "quickmart_kilimani", "Quickmart Kilimani", "supermarket", "Supermarket & Household", "Kilimani, Nairobi", 130L, 30L, 4.7,
                listOf(
                    SeedProduct("Kabras Sugar 2kg", "Locally milled Kenyan brown sugar", "Pantry", 340L, 85L),
                    SeedProduct("Mwea Pishori Rice 2kg", "Fragrant Kenyan grade-1 pishori rice", "Unga & Grains", 420L, 65L),
                    SeedProduct("Indomie Chicken (5 Pack)", "Instant noodles family bundle", "Snacks", 260L, 110L),
                    SeedProduct("Blue Band Margarine 500g", "Classic breakfast spread", "Dairy", 295L, 60L),
                    SeedProduct("Ariel Washing Powder 1kg", "Detergent for everyday laundry", "Household", 410L, 75L)
                )
            ),
            SeedMerchant(
                "kileleshwa_greens", "Kileleshwa Organic Grocer", "grocery", "Fresh Produce & Farm", "Kileleshwa, Nairobi", 100L, 30L, 4.9,
                listOf(
                    SeedProduct("Hass Avocados (4 Pack)", "Ripe Murang'a export-grade avocados", "Fruits", 180L, 60L),
                    SeedProduct("Sukuma & Spinach Bundle", "Farm-fresh Nairobi leafy greens", "Vegetables", 90L, 90L),
                    SeedProduct("Kienyeji Eggs (Tray of 30)", "Free-range Kenyan farm eggs", "Eggs & Dairy", 620L, 35L),
                    SeedProduct("Ripe Tomatoes (1kg)", "Fresh red Roma tomatoes", "Vegetables", 130L, 80L),
                    SeedProduct("Sweet Bananas (Bunch)", "Juicy Meru highland bananas", "Fruits", 160L, 50L)
                )
            )
        )

        for (m in seedMerchants) {
            db.collection("merchants").document(m.id).set(
                mapOf(
                    "ownerId" to uid,
                    "businessName" to m.name,
                    "merchantType" to m.type,
                    "category" to m.category,
                    "zone" to m.zone,
                    "openingHours" to "07:00 - 22:30",
                    "deliveryFeeKes" to m.fee,
                    "etaMinutes" to m.eta,
                    "rating" to m.rating,
                    "storeOpen" to true,
                    "verificationStatus" to "approved",
                    "commissionRatePct" to 15.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            m.products.forEachIndexed { idx, prod ->
                val pId = "${m.id}_item_$idx"
                db.collection("merchants").document(m.id).collection("products").document(pId).set(
                    mapOf(
                        "merchantId" to m.id,
                        "ownerId" to uid,
                        "title" to prod.title,
                        "description" to prod.desc,
                        "category" to prod.cat,
                        "priceKes" to prod.price,
                        "stockCount" to prod.stock,
                        "available" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

        // 4. Sample Ride Requests (Boda & Taxi)
        db.collection("ride_requests").document("demo_ride_boda_1").set(
            mapOf(
                "customerId" to uid,
                "customerName" to "Gimani Demo Customer",
                "vehicleType" to "boda",
                "pickupAddress" to "Sarit Centre, Westlands",
                "destinationAddress" to "Kencom Stage, Nairobi CBD",
                "distanceKm" to 5.4,
                "estimatedFareKes" to 270L,
                "paymentMethod" to "mpesa",
                "paymentStatus" to "pending_verification",
                "status" to "requested",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        db.collection("ride_requests").document("demo_ride_taxi_1").set(
            mapOf(
                "customerId" to uid,
                "customerName" to "Gimani Demo Customer",
                "vehicleType" to "car",
                "pickupAddress" to "Yaya Centre, Kilimani",
                "destinationAddress" to "JKIA Terminal 1A, Mombasa Rd",
                "distanceKm" to 18.2,
                "estimatedFareKes" to 1200L,
                "paymentMethod" to "mpesa",
                "paymentStatus" to "pending_verification",
                "scheduledTime" to "Today 16:00 EAT",
                "status" to "requested",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // 5. Sample Food Order
        db.collection("food_orders").document("demo_food_order_1").set(
            mapOf(
                "customerId" to uid,
                "customerName" to "Gimani Demo Customer",
                "merchantId" to "nyama_mama_westlands",
                "merchantName" to "Nyama Mama Express",
                "merchantOwnerId" to uid,
                "deliveryAddress" to "Westlands Commercial Centre",
                "itemsSummary" to "1x Nyama Choma Platter, 2x Fresh Passion Juice",
                "specialInstructions" to "Call $demoPhone at the gate",
                "subtotalKes" to 1590L,
                "deliveryFeeKes" to 150L,
                "totalKes" to 1740L,
                "paymentMethod" to "mpesa",
                "paymentStatus" to "pending_verification",
                "prepMinutes" to 25L,
                "otpCode" to "4829",
                "status" to "placed",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // 6. Sample Parcel Deliveries (using +254724017554)
        db.collection("parcel_orders").document("demo_parcel_1").set(
            mapOf(
                "customerId" to uid,
                "senderName" to "Gimani Art Studio",
                "recipientName" to "Faith Njeri",
                "recipientPhone" to demoPhone,
                "pickupAddress" to "Westlands Arcade, Nairobi",
                "destinationAddress" to "Upper Hill Plaza, Nairobi",
                "parcelCategory" to "Documents",
                "parcelDescription" to "Signed business contract envelope (sealed)",
                "weightKg" to 0.5,
                "urgency" to "express",
                "fragileOrOversized" to false,
                "estimatedFareKes" to 290L,
                "paymentMethod" to "mpesa",
                "paymentStatus" to "pending_verification",
                "deliveryOtp" to "7314",
                "status" to "requested",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        db.collection("parcel_orders").document("demo_parcel_2").set(
            mapOf(
                "customerId" to uid,
                "senderName" to "Gimani Art Studio",
                "recipientName" to "David Kamau",
                "recipientPhone" to demoPhone,
                "pickupAddress" to "Kilimani Studio, Ring Rd",
                "destinationAddress" to "Lavington Mall, Nairobi",
                "parcelCategory" to "Electronics",
                "parcelDescription" to "Framed canvas print + wireless tablet (handle gently)",
                "weightKg" to 4.5,
                "urgency" to "same_day",
                "fragileOrOversized" to true,
                "estimatedFareKes" to 420L,
                "paymentMethod" to "cash",
                "paymentStatus" to "cash_due",
                "deliveryOtp" to "9052",
                "status" to "awaiting_approval",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        db.collection("parcel_orders").document("demo_parcel_3").set(
            mapOf(
                "customerId" to uid,
                "senderName" to "Gimani Art Studio",
                "recipientName" to "Mary Achieng",
                "recipientPhone" to demoPhone,
                "pickupAddress" to "Biashara Street, CBD",
                "destinationAddress" to "Parklands 3rd Avenue",
                "parcelCategory" to "Clothing",
                "parcelDescription" to "Custom branded delivery uniforms (3 pcs)",
                "weightKg" to 2.2,
                "urgency" to "standard",
                "fragileOrOversized" to false,
                "estimatedFareKes" to 210L,
                "paymentMethod" to "mpesa",
                "paymentStatus" to "pending_verification",
                "deliveryOtp" to "3186",
                "status" to "requested",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // 7. Sample Courier Shipment
        db.collection("courier_shipments").document("demo_courier_1").set(
            mapOf(
                "customerId" to uid,
                "businessName" to "Gimani Art & Print Kenya",
                "trackingNumber" to "TCC-202601",
                "serviceKind" to "multi_stop",
                "pickupLocation" to "Westlands Hub, Nairobi",
                "stopsSummary" to "1. Upper Hill Towers\n2. Industrial Area Road C\n3. Karen Shopping Centre",
                "stopCount" to 3L,
                "billingMode" to "mpesa",
                "estimatedTotalKes" to 710L,
                "recipientOtp" to "6409",
                "status" to "booked",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // 8. Sample Support Ticket
        db.collection("support_tickets").document("demo_ticket_1").set(
            mapOf(
                "userId" to uid,
                "reporterName" to "Gimani Demo Desk ($demoEmail)",
                "category" to "Parcel",
                "relatedOrderId" to "demo_parcel_2",
                "description" to "Please confirm fragile canvas packaging pickup window at $demoPhone.",
                "status" to "open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        // 9. Kenya Promotions
        val seedPromos = listOf(
            Triple("KARIBU200", "KES 200 off your first Nairobi grocery or food order", 200L to 600L),
            Triple("BODA50", "KES 50 off any Boda Boda express ride in Nairobi", 50L to 150L),
            Triple("NAIVAS150", "KES 150 off Naivas or Quickmart basket orders", 150L to 1000L)
        )
        for ((code, title, amounts) in seedPromos) {
            db.collection("promotions").document(code).set(
                mapOf(
                    "code" to code,
                    "title" to title,
                    "discountKes" to amounts.first,
                    "minOrderKes" to amounts.second,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        writeAuditLog(
            uid,
            "seed_full_demo_data",
            "tembeza/*",
            "Seeded 8 boda/taxi riders, 7 restaurants/supermarkets (32 items), rides, food order, 3 parcels, courier, ticket & 3 promos ($demoPhone / $demoEmail)"
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "merchants")
        Result.failure(e)
    }

    private suspend fun writeAuditLog(actorUid: String, action: String, targetPath: String, summary: String) {
        db.collection("audit_logs").document().set(
            mapOf(
                "actorUid" to actorUid,
                "actorEmail" to (auth.currentUser?.email ?: "").take(120),
                "action" to action.take(80),
                "targetPath" to targetPath.take(160),
                "summary" to summary.take(500),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }
}
