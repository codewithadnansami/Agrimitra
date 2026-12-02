package com.farmconnect.app.utils

import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.Chat
import com.farmconnect.app.data.model.ListingStatus
import com.farmconnect.app.data.model.Message
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.QualityGrade
import com.farmconnect.app.data.model.QuantityUnit
import com.farmconnect.app.data.model.UserRole
import com.google.firebase.firestore.DocumentSnapshot

fun DocumentSnapshot.toProduct(): Product? {
    if (!exists()) return null
    return try {
        val idVal = getString("id") ?: id
        val sellerIdVal = getString("sellerId") ?: ""
        val sellerNameVal = getString("sellerName") ?: ""
        val sellerRoleVal = UserRole.fromString(getString("sellerRole"))
        val sellerPhoneVal = getString("sellerPhone") ?: ""
        val brokerIdVal = getString("brokerId")
        val brokerNameVal = getString("brokerName")
        val nameVal = getString("name") ?: ""
        val categoryVal = Category.fromString(getString("category"))
        val varietyVal = getString("variety") ?: ""
        val descriptionVal = getString("description") ?: ""
        val imagesVal = (get("images") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
        val qualityGradeVal = QualityGrade.fromString(getString("qualityGrade"))
        val availableQuantityVal = getDouble("availableQuantity") ?: getLong("availableQuantity")?.toDouble() ?: 0.0
        val quantityUnitVal = QuantityUnit.fromString(getString("quantityUnit"))
        val pricePerUnitVal = getDouble("pricePerUnit") ?: getLong("pricePerUnit")?.toDouble() ?: 0.0
        val isNegotiableVal = getBoolean("isNegotiable") ?: true
        val minOrderQuantityVal = getDouble("minOrderQuantity") ?: getLong("minOrderQuantity")?.toDouble() ?: 1.0
        val harvestDateVal = getString("harvestDate") ?: ""
        val stateVal = getString("state") ?: ""
        val districtVal = getString("district") ?: ""
        val villageOrTownVal = getString("villageOrTown") ?: ""
        val isOrganicVal = getBoolean("isOrganic") ?: false
        val deliveryAvailableVal = getBoolean("deliveryAvailable") ?: true
        val pickupAvailableVal = getBoolean("pickupAvailable") ?: true
        val statusVal = ListingStatus.fromString(getString("status"))
        val createdAtVal = getLong("createdAt") ?: System.currentTimeMillis()
        val updatedAtVal = getLong("updatedAt") ?: System.currentTimeMillis()
        val viewCountVal = getLong("viewCount")?.toInt() ?: 0

        Product(
            id = idVal,
            sellerId = sellerIdVal,
            sellerName = sellerNameVal,
            sellerRole = sellerRoleVal,
            sellerPhone = sellerPhoneVal,
            brokerId = brokerIdVal,
            brokerName = brokerNameVal,
            name = nameVal,
            category = categoryVal,
            variety = varietyVal,
            description = descriptionVal,
            images = imagesVal,
            qualityGrade = qualityGradeVal,
            availableQuantity = availableQuantityVal,
            quantityUnit = quantityUnitVal,
            pricePerUnit = pricePerUnitVal,
            isNegotiable = isNegotiableVal,
            minOrderQuantity = minOrderQuantityVal,
            harvestDate = harvestDateVal,
            state = stateVal,
            district = districtVal,
            villageOrTown = villageOrTownVal,
            isOrganic = isOrganicVal,
            deliveryAvailable = deliveryAvailableVal,
            pickupAvailable = pickupAvailableVal,
            status = statusVal,
            createdAt = createdAtVal,
            updatedAt = updatedAtVal,
            viewCount = viewCountVal
        )
    } catch (e: Exception) {
        toObject(Product::class.java)
    }
}

fun Product.toMap(): Map<String, Any?> {
    return mapOf(
        "id" to id,
        "sellerId" to sellerId,
        "sellerName" to sellerName,
        "sellerRole" to sellerRole.name,
        "sellerPhone" to sellerPhone,
        "brokerId" to brokerId,
        "brokerName" to brokerName,
        "name" to name,
        "category" to category.name,
        "variety" to variety,
        "description" to description,
        "images" to images,
        "qualityGrade" to qualityGrade.name,
        "availableQuantity" to availableQuantity,
        "quantityUnit" to quantityUnit.name,
        "pricePerUnit" to pricePerUnit,
        "isNegotiable" to isNegotiable,
        "minOrderQuantity" to minOrderQuantity,
        "harvestDate" to harvestDate,
        "state" to state,
        "district" to district,
        "villageOrTown" to villageOrTown,
        "isOrganic" to isOrganic,
        "deliveryAvailable" to deliveryAvailable,
        "pickupAvailable" to pickupAvailable,
        "status" to status.name,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt,
        "viewCount" to viewCount
    )
}

fun DocumentSnapshot.toChat(): Chat? {
    if (!exists()) return null
    return try {
        val idVal = getString("id") ?: id
        val productIdVal = getString("productId") ?: ""
        val productNameVal = getString("productName") ?: ""
        val productImageVal = getString("productImage") ?: ""
        val buyerIdVal = getString("buyerId") ?: ""
        val sellerIdVal = getString("sellerId") ?: ""
        val participantIdsVal = (get("participantIds") as? List<*>)?.mapNotNull { it?.toString() }
            ?: listOfNotNull(buyerIdVal.ifEmpty { null }, sellerIdVal.ifEmpty { null })
        @Suppress("UNCHECKED_CAST")
        val participantNamesVal = (get("participantNames") as? Map<String, String>) ?: emptyMap()
        val lastMessageVal = getString("lastMessage") ?: ""
        val lastMessageTimestampVal = getLong("lastMessageTimestamp") ?: getLong("updatedAt") ?: System.currentTimeMillis()
        @Suppress("UNCHECKED_CAST")
        val unreadCountRaw = (get("unreadCount") as? Map<String, *>) ?: emptyMap<String, Any>()
        val unreadCountMap = unreadCountRaw.mapValues { (_, v) -> (v as? Long)?.toInt() ?: (v as? Int) ?: 0 }
        val createdAtVal = getLong("createdAt") ?: System.currentTimeMillis()
        val updatedAtVal = getLong("updatedAt") ?: lastMessageTimestampVal

        Chat(
            id = idVal,
            productId = productIdVal,
            productName = productNameVal,
            productImage = productImageVal,
            buyerId = buyerIdVal,
            sellerId = sellerIdVal,
            participantIds = participantIdsVal,
            participantNames = participantNamesVal,
            lastMessage = lastMessageVal,
            lastMessageTimestamp = lastMessageTimestampVal,
            unreadCount = unreadCountMap,
            createdAt = createdAtVal,
            updatedAt = updatedAtVal
        )
    } catch (e: Exception) {
        toObject(Chat::class.java)
    }
}

fun Chat.toMap(): Map<String, Any?> {
    return mapOf(
        "id" to id,
        "productId" to productId,
        "productName" to productName,
        "productImage" to productImage,
        "buyerId" to buyerId,
        "sellerId" to sellerId,
        "participantIds" to participantIds,
        "participantNames" to participantNames,
        "lastMessage" to lastMessage,
        "lastMessageTimestamp" to lastMessageTimestamp,
        "unreadCount" to unreadCount,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )
}

fun DocumentSnapshot.toMessage(): Message? {
    if (!exists()) return null
    return try {
        val idVal = getString("id") ?: getString("messageId") ?: id
        val chatIdVal = getString("chatId") ?: ""
        val senderIdVal = getString("senderId") ?: ""
        val senderNameVal = getString("senderName") ?: ""
        val textVal = getString("text") ?: ""
        val timestampVal = getLong("timestamp") ?: getLong("createdAt") ?: System.currentTimeMillis()
        val isReadVal = getBoolean("isRead") ?: false
        val attachedProductIdVal = getString("attachedProductId")
        val attachedOfferIdVal = getString("attachedOfferId")

        Message(
            id = idVal,
            chatId = chatIdVal,
            senderId = senderIdVal,
            senderName = senderNameVal,
            text = textVal,
            timestamp = timestampVal,
            isRead = isReadVal,
            attachedProductId = attachedProductIdVal,
            attachedOfferId = attachedOfferIdVal
        )
    } catch (e: Exception) {
        toObject(Message::class.java)
    }
}

fun Message.toMap(): Map<String, Any?> {
    return mapOf(
        "id" to id,
        "chatId" to chatId,
        "senderId" to senderId,
        "senderName" to senderName,
        "text" to text,
        "timestamp" to timestamp,
        "createdAt" to timestamp,
        "messageType" to "TEXT",
        "isRead" to isRead,
        "attachedProductId" to attachedProductId,
        "attachedOfferId" to attachedOfferId
    )
}
