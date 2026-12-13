package com.bibekgc09stack.socialshop.data

data class User(
    val id: String,
    val username: String,
    val name: String,
    val avatar: String,
    val bio: String,
    val followers: Int,
    val following: Int,
    val isShop: Boolean = false,
)

data class Product(
    val id: String,
    val title: String,
    val price: Int,
    val description: String,
    val image: String,
    val shopId: String,
    val category: String,
    val rating: Float,
)

data class CartLine(
    val productId: String,
    val qty: Int,
)

object MockData {

    val currentUser = User(
        id = "user_1",
        username = "tech_lover",
        name = "Alex Johnson",
        avatar = "https://ui-avatars.com/api/?name=Alex+Johnson&background=2196F3&color=fff",
        bio = "Tech enthusiast and shopaholic",
        followers = 156,
        following = 89,
        isShop = false,
    )

    val users: List<User> = listOf(
        currentUser,
        User(
            id = "shop_1",
            username = "techstore",
            name = "TechStore",
            avatar = "https://ui-avatars.com/api/?name=TechStore&background=FF9800&color=fff",
            bio = "Latest electronics and gadgets",
            followers = 12500,
            following = 12,
            isShop = true,
        ),
        User(
            id = "shop_2",
            username = "fashionhub",
            name = "FashionHub",
            avatar = "https://ui-avatars.com/api/?name=FashionHub&background=E91E63&color=fff",
            bio = "Trendy fashion for everyone",
            followers = 8900,
            following = 34,
            isShop = true,
        ),
        User(
            id = "shop_3",
            username = "fitstore",
            name = "FitStore",
            avatar = "https://ui-avatars.com/api/?name=FitStore&background=4CAF50&color=fff",
            bio = "Sports and fitness gear",
            followers = 5300,
            following = 8,
            isShop = true,
        ),
        User(
            id = "user_2",
            username = "gadgetguru",
            name = "Gadget Guru",
            avatar = "https://ui-avatars.com/api/?name=Gadget+Guru&background=9C27B0&color=fff",
            bio = "Reviews daily tech",
            followers = 47000,
            following = 210,
            isShop = false,
        ),
    )

    val products: List<Product> = listOf(
        Product(
            id = "p1",
            title = "Smartphone X1",
            price = 799,
            description = "Latest flagship smartphone with incredible camera and performance",
            image = "https://picsum.photos/seed/smartphone/800/600",
            shopId = "shop_1",
            category = "Electronics",
            rating = 4.8f,
        ),
        Product(
            id = "p2",
            title = "Vintage Jacket",
            price = 120,
            description = "Genuine leather vintage jacket, premium quality, size M",
            image = "https://picsum.photos/seed/jacket/800/600",
            shopId = "shop_2",
            category = "Fashion",
            rating = 4.5f,
        ),
        Product(
            id = "p3",
            title = "Noise Cancelling Headphones",
            price = 299,
            description = "Premium audio experience with active noise cancellation",
            image = "https://picsum.photos/seed/headphones/800/600",
            shopId = "shop_1",
            category = "Electronics",
            rating = 4.7f,
        ),
        Product(
            id = "p4",
            title = "Smart Watch Pro",
            price = 199,
            description = "Fitness tracking, calls and notifications on your wrist",
            image = "https://picsum.photos/seed/watch/800/600",
            shopId = "shop_1",
            category = "Electronics",
            rating = 4.6f,
        ),
        Product(
            id = "p5",
            title = "Running Sneakers",
            price = 149,
            description = "Lightweight breathable sneakers for daily running",
            image = "https://picsum.photos/seed/sneakers/800/600",
            shopId = "shop_3",
            category = "Sports",
            rating = 4.4f,
        ),
        Product(
            id = "p6",
            title = "Aviator Sunglasses",
            price = 89,
            description = "Classic UV400 protected aviator sunglasses",
            image = "https://picsum.photos/seed/sunglasses/800/600",
            shopId = "shop_2",
            category = "Fashion",
            rating = 4.3f,
        ),
    )

    fun userById(id: String): User? = users.find { it.id == id }

    fun productById(id: String): Product? = products.find { it.id == id }

    fun isShop(id: String): Boolean = userById(id)?.isShop == true
}
