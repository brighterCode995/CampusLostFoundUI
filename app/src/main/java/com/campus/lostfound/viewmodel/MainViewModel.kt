package com.campus.lostfound.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.lostfound.data.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel : ViewModel() {

    private val defaultUser = User(
        id = 1L,
        fullName = "Bright Mutholo",
        studentId = "STU-0001",
        email = "brightmutholo.makumbo@gmail.com",
        phone = "+265 999 123 456"
    )

    private val _user = MutableStateFlow<User?>(defaultUser)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val sampleItems = mutableListOf(
        Item(
            id = 1L,
            name = "iPhone 14",
            category = "Electronics",
            description = "Black iPhone 14 with a clear protective case found on the library second floor study table.",
            location = "Library",
            date = "12 Apr 2025",
            type = ItemType.FOUND,
            status = ItemStatus.FOUND,
            reporterId = 1L,
            reporterName = "Bright Mutholo",
            reporterPhone = "+265 999 123 456"
        ),
        Item(
            id = 2L,
            name = "Blue Backpack",
            category = "Bags",
            description = "Blue Nike backpack containing engineering textbooks and a silver water bottle.",
            location = "Engineering Block",
            date = "10 Apr 2025",
            type = ItemType.LOST,
            status = ItemStatus.LOST,
            reporterId = 1L,
            reporterName = "Bright Mutholo",
            reporterPhone = "+265 999 123 456"
        ),
        Item(
            id = 3L,
            name = "Leather Wallet",
            category = "Wallets",
            description = "Brown leather wallet containing student ID and cafeteria cards.",
            location = "Cafeteria",
            date = "08 Apr 2025",
            type = ItemType.FOUND,
            status = ItemStatus.FOUND,
            reporterId = 2L,
            reporterName = "John Phiri",
            reporterPhone = "+265 888 234 567"
        ),
        Item(
            id = 4L,
            name = "Samsung Galaxy S22",
            category = "Electronics",
            description = "Phantom Black Galaxy S22 with cracked screen protector left in Lecture Hall A.",
            location = "Lecture Hall",
            date = "15 Apr 2025",
            type = ItemType.LOST,
            status = ItemStatus.LOST,
            reporterId = 1L,
            reporterName = "Bright Mutholo",
            reporterPhone = "+265 999 123 456"
        ),
        Item(
            id = 5L,
            name = "Computer Science Textbooks",
            category = "Books",
            description = "Set of 2 textbooks: Data Structures & Algorithms and Mobile App Development.",
            location = "Library",
            date = "05 Apr 2025",
            type = ItemType.LOST,
            status = ItemStatus.RECOVERED,
            reporterId = 1L,
            reporterName = "Bright Mutholo",
            reporterPhone = "+265 999 123 456"
        )
    )

    private val _items = MutableStateFlow<List<Item>>(sampleItems)
    val refresh = MutableStateFlow(0)
    val query = MutableStateFlow("")
    val filter = MutableStateFlow<ItemType?>(null) // null = All
    val myTab = MutableStateFlow(ItemType.LOST)

    fun isLoggedIn(): Boolean = _user.value != null

    val searchResults: StateFlow<List<Item>> =
        combine(query, filter, _items, refresh) { q, f, items, _ ->
            items.filter { item ->
                val matchesQuery = q.isBlank() ||
                        item.name.contains(q, ignoreCase = true) ||
                        item.category.contains(q, ignoreCase = true) ||
                        item.description.contains(q, ignoreCase = true) ||
                        item.location.contains(q, ignoreCase = true)
                val matchesType = f == null || item.type == f
                matchesQuery && matchesType
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), sampleItems)

    val myReports: StateFlow<List<Item>> =
        combine(user, myTab, _items, refresh) { u, t, items, _ ->
            if (u == null) emptyList()
            else items.filter { it.reporterId == u.id && it.type == t }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getItem(id: Long): Item? = _items.value.find { it.id == id }

    // ---------- auth ----------
    fun login(email: String, password: String, onResult: (String?) -> Unit) {
        _user.value = User(
            id = 1L,
            fullName = if (email.contains("@")) email.substringBefore('@').replaceFirstChar { it.uppercase() } else "Campus User",
            studentId = "STU-0001",
            email = email.trim(),
            phone = "+265 999 123 456"
        )
        onResult(null)
    }

    fun register(name: String, studentId: String, email: String, phone: String,
                 password: String, onResult: (String?) -> Unit) {
        _user.value = User(
            id = System.currentTimeMillis(),
            fullName = name.trim(),
            studentId = studentId.trim(),
            email = email.trim(),
            phone = phone.trim()
        )
        onResult(null)
    }

    fun logout() {
        _user.value = null
    }

    fun changePassword(newPassword: String, onDone: () -> Unit) {
        onDone()
    }

    // ---------- items ----------
    fun submitItem(type: ItemType, name: String, category: String, description: String,
                   location: String, date: String, imageUri: String?, onDone: () -> Unit) {
        val reporter = _user.value ?: defaultUser
        val newItem = Item(
            id = System.currentTimeMillis(),
            name = name.trim(),
            category = category,
            description = description.trim(),
            location = location,
            date = date,
            imageUri = imageUri,
            type = type,
            status = if (type == ItemType.LOST) ItemStatus.LOST else ItemStatus.FOUND,
            reporterId = reporter.id,
            reporterName = reporter.fullName,
            reporterPhone = reporter.phone
        )
        _items.value = listOf(newItem) + _items.value
        refresh.value++
        onDone()
    }

    fun updateStatus(id: Long, status: ItemStatus, onDone: () -> Unit) {
        _items.value = _items.value.map { if (it.id == id) it.copy(status = status) else it }
        refresh.value++
        onDone()
    }
}
