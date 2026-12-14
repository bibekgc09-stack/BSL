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
    val mrp: Int,
    val description: String,
    val image: String,
    val gallery: List<String>,
    val shopId: String,
    val category: String,
    val rating: Float,
)

data class CartLine(
    val productId: String,
    val qty: Int,
)

data class Review(
    val name: String,
    val rating: Int,
    val date: String,
    val title: String,
    val text: String,
    val helpful: Int,
)

data class Address(
    val name: String,
    val line: String,
    val pincode: String,
    val type: String,
)

data class Order(
    val id: String,
    val items: List<CartLine>,
    val total: Int,
    val addressIndex: Int,
    val paymentMethod: String,
    val dateLabel: String,
)

object MockData {

    val currentUser = User(
        id = "user_1",
        username = "tech_lover",
        name = "Alex Johnson",
        avatar = "https://ui-avatars.com/api/?name=Alex+Johnson&background=4F46E5&color=fff",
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
            avatar = "https://ui-avatars.com/api/?name=TechStore&background=F97316&color=fff",
            bio = "Latest electronics and gadgets",
            followers = 12500,
            following = 12,
            isShop = true,
        ),
        User(
            id = "shop_2",
            username = "fashionhub",
            name = "FashionHub",
            avatar = "https://ui-avatars.com/api/?name=FashionHub&background=EC4899&color=fff",
            bio = "Trendy fashion for everyone",
            followers = 8900,
            following = 34,
            isShop = true,
        ),
        User(
            id = "shop_3",
            username = "fitstore",
            name = "FitStore",
            avatar = "https://ui-avatars.com/api/?name=FitStore&background=16A34A&color=fff",
            bio = "Sports and fitness gear",
            followers = 5300,
            following = 8,
            isShop = true,
        ),
        User(
            id = "user_2",
            username = "gadgetguru",
            name = "Gadget Guru",
            avatar = "https://ui-avatars.com/api/?name=Gadget+Guru&background=7C3AED&color=fff",
            bio = "Reviews daily tech",
            followers = 47000,
            following = 210,
            isShop = false,
        ),
    )

    private fun gallery(seed: String): List<String> = listOf(
        "https://picsum.photos/seed/$seed/800/600",
        "https://picsum.photos/seed/$seed-b/800/600",
        "https://picsum.photos/seed/$seed-c/800/600",
    )

    val products: List<Product> = listOf(
        Product(
            id = "p1", title = "Smartphone X1", price = 799, mrp = 999,
            description = "Latest flagship smartphone with incredible camera and performance",
            image = "https://picsum.photos/seed/smartphone/800/600",
            gallery = gallery("smartphone"),
            shopId = "shop_1", category = "Electronics", rating = 4.8f,
        ),
        Product(
            id = "p2", title = "Vintage Jacket", price = 120, mrp = 199,
            description = "Genuine leather vintage jacket, premium quality, size M",
            image = "https://picsum.photos/seed/jacket/800/600",
            gallery = gallery("jacket"),
            shopId = "shop_2", category = "Fashion", rating = 4.5f,
        ),
        Product(
            id = "p3", title = "Noise Cancelling Headphones", price = 299, mrp = 399,
            description = "Premium audio experience with active noise cancellation",
            image = "https://picsum.photos/seed/headphones/800/600",
            gallery = gallery("headphones"),
            shopId = "shop_1", category = "Electronics", rating = 4.7f,
        ),
        Product(
            id = "p4", title = "Smart Watch Pro", price = 199, mrp = 299,
            description = "Fitness tracking, calls and notifications on your wrist",
            image = "https://picsum.photos/seed/watch/800/600",
            gallery = gallery("watch"),
            shopId = "shop_1", category = "Electronics", rating = 4.6f,
        ),
        Product(
            id = "p5", title = "Running Sneakers", price = 149, mrp = 249,
            description = "Lightweight breathable sneakers for daily running",
            image = "https://picsum.photos/seed/sneakers/800/600",
            gallery = gallery("sneakers"),
            shopId = "shop_3", category = "Sports", rating = 4.4f,
        ),
        Product(
            id = "p6", title = "Aviator Sunglasses", price = 89, mrp = 149,
            description = "Classic UV400 protected aviator sunglasses",
            image = "https://picsum.photos/seed/sunglasses/800/600",
            gallery = gallery("sunglasses"),
            shopId = "shop_2", category = "Fashion", rating = 4.3f,
        ),
        Product(
            id = "p7", title = "Bluetooth Speaker", price = 1499, mrp = 2499,
            description = "Thumping bass, 12-hour playtime, waterproof design",
            image = "https://picsum.photos/seed/speaker/800/600",
            gallery = gallery("speaker"),
            shopId = "shop_1", category = "Electronics", rating = 4.6f,
        ),
        Product(
            id = "p8", title = "Cotton Graphic T-Shirt", price = 499, mrp = 999,
            description = "Soft breathable cotton t-shirt with premium print",
            image = "https://picsum.photos/seed/tshirt/800/600",
            gallery = gallery("tshirt"),
            shopId = "shop_2", category = "Fashion", rating = 4.2f,
        ),
        Product(
            id = "p9", title = "Anti-Skid Yoga Mat 6mm", price = 399, mrp = 799,
            description = "Extra thick anti-skid yoga mat for home workouts",
            image = "https://picsum.photos/seed/yoga/800/600",
            gallery = gallery("yoga"),
            shopId = "shop_3", category = "Sports", rating = 4.5f,
        ),
        Product(
            id = "p10", title = "Home Dumbbell Set 10kg", price = 999, mrp = 1999,
            description = "Adjustable home gym dumbbell set with storage case",
            image = "https://picsum.photos/seed/dumbbell/800/600",
            gallery = gallery("dumbbell"),
            shopId = "shop_3", category = "Sports", rating = 4.4f,
        ),
        Product(
            id = "p11", title = "Vitamin C Face Cream", price = 299, mrp = 599,
            description = "Glowing skin formula with Vitamin C and hyaluronic acid",
            image = "https://picsum.photos/seed/facecream/800/600",
            gallery = gallery("facecream"),
            shopId = "shop_2", category = "Beauty", rating = 4.3f,
        ),
        Product(
            id = "p12", title = "Matte Lipstick Set of 4", price = 349, mrp = 699,
            description = "Long-lasting matte lipsticks, 4 trendy shades combo",
            image = "https://picsum.photos/seed/lipstick/800/600",
            gallery = gallery("lipstick"),
            shopId = "shop_2", category = "Beauty", rating = 4.1f,
        ),
        Product(
            id = "p13", title = "Ceramic Mug Set of 6", price = 449, mrp = 899,
            description = "Handcrafted ceramic mugs, dishwasher and microwave safe",
            image = "https://picsum.photos/seed/mug/800/600",
            gallery = gallery("mug"),
            shopId = "shop_2", category = "Home", rating = 4.6f,
        ),
    )

    val reviews: List<Review> = listOf(
        Review(
            name = "Priya Sharma", rating = 5, date = "12 Dec 2026",
            title = "Bahut badhiya quality!",
            text = "Product bilkul photo jaisa hai. Delivery bhi ek din me ho gayi. Bahut khush hoon!",
            helpful = 128,
        ),
        Review(
            name = "Rahul Verma", rating = 4, date = "8 Dec 2026",
            title = "Value for money",
            text = "Quality price ke hisab se bahut achhi hai. Packaging bhi solid thi.",
            helpful = 64,
        ),
        Review(
            name = "Sneha Patel", rating = 5, date = "2 Dec 2026",
            title = "Highly recommended",
            text = "Dusri baar order kar rahi hoon. Shop ka service bahut badhiya hai.",
            helpful = 41,
        ),
        Review(
            name = "Amit Kumar", rating = 3, date = "25 Nov 2026",
            title = "Theek hai",
            text = "Product theek hai lekin delivery 2 din late ho gayi thi.",
            helpful = 12,
        ),
    )

    fun userById(id: String): User? = users.find { it.id == id }

    fun productById(id: String): Product? = products.find { it.id == id }

    fun isShop(id: String): Boolean = userById(id)?.isShop == true

    fun shops(): List<User> = users.filter { it.isShop }

    fun formatCount(count: Int): String =
        if (count >= 1000) "${count / 1000}k" else count.toString()
}
