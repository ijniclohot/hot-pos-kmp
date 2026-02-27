package com.example.myapplication.data

import com.example.myapplication.data.entities.ProductEntity

object DummyData {

    val products = listOf(
        // ── Coffee ──
        ProductEntity(
            name = "Espresso",
            description = "Kopi hitam pekat dari biji pilihan, diseduh dengan tekanan tinggi",
            price = 18000.0,
            stock = 100,
            sku = "COF-001"
        ),
        ProductEntity(
            name = "Americano",
            description = "Espresso yang diencerkan dengan air panas, rasa lembut dan ringan",
            price = 22000.0,
            stock = 100,
            sku = "COF-002"
        ),
        ProductEntity(
            name = "Cappuccino",
            description = "Espresso dengan susu steamed dan foam lembut",
            price = 28000.0,
            stock = 80,
            sku = "COF-003"
        ),
        ProductEntity(
            name = "Caffe Latte",
            description = "Espresso dengan susu steamed yang creamy",
            price = 28000.0,
            stock = 80,
            sku = "COF-004"
        ),
        ProductEntity(
            name = "Mocha",
            description = "Espresso dengan cokelat, susu steamed, dan whipped cream",
            price = 32000.0,
            stock = 60,
            sku = "COF-005"
        ),
        ProductEntity(
            name = "Flat White",
            description = "Double espresso dengan susu steamed halus, gaya Australia",
            price = 30000.0,
            stock = 0,
            sku = "COF-006"
        ),

        // ── Non-Coffee Drinks ──
        ProductEntity(
            name = "Matcha Latte",
            description = "Matcha Jepang premium dengan susu segar",
            price = 30000.0,
            stock = 50,
            sku = "DRK-001"
        ),
        ProductEntity(
            name = "Cokelat Panas",
            description = "Minuman cokelat kaya rasa dengan susu steamed",
            price = 26000.0,
            stock = 70,
            sku = "DRK-002"
        ),
        ProductEntity(
            name = "Es Teh Manis",
            description = "Teh manis dingin khas Indonesia, segar dan nikmat",
            price = 8000.0,
            stock = 150,
            sku = "DRK-003"
        ),
        ProductEntity(
            name = "Jus Jeruk Segar",
            description = "Jeruk segar diperas langsung tanpa gula tambahan",
            price = 20000.0,
            stock = 45,
            sku = "DRK-004"
        ),
        ProductEntity(
            name = "Air Mineral",
            description = "Air mineral kemasan 600ml",
            price = 5000.0,
            stock = 200,
            sku = "DRK-005"
        ),

        // ── Snacks & Pastry ──
        ProductEntity(
            name = "Croissant",
            description = "Pastry mentega renyah, dipanggang segar setiap hari",
            price = 18000.0,
            stock = 40,
            sku = "SNK-001"
        ),
        ProductEntity(
            name = "Roti Bakar",
            description = "Roti bakar dengan selai cokelat dan keju",
            price = 15000.0,
            stock = 50,
            sku = "SNK-002"
        ),
        ProductEntity(
            name = "Pisang Goreng (5 pcs)",
            description = "Pisang goreng crispy dengan taburan gula halus",
            price = 12000.0,
            stock = 60,
            sku = "SNK-003"
        ),
        ProductEntity(
            name = "Kentang Goreng",
            description = "French fries crispy disajikan dengan saus sambal mayo",
            price = 20000.0,
            stock = 40,
            sku = "SNK-004"
        ),

        // ── Meals ──
        ProductEntity(
            name = "Nasi Goreng",
            description = "Nasi goreng spesial dengan telur, ayam, dan kerupuk",
            price = 25000.0,
            stock = 30,
            sku = "MEAL-001"
        ),
        ProductEntity(
            name = "Mie Goreng",
            description = "Mie goreng dengan sayuran, telur, dan bumbu khas",
            price = 23000.0,
            stock = 30,
            sku = "MEAL-002"
        ),
        ProductEntity(
            name = "Ayam Geprek",
            description = "Ayam crispy geprek dengan sambal bawang pedas",
            price = 28000.0,
            stock = 25,
            sku = "MEAL-003"
        ),
        ProductEntity(
            name = "Sandwich Ayam",
            description = "Ayam panggang dengan selada dan tomat di roti ciabatta",
            price = 30000.0,
            stock = 20,
            sku = "MEAL-004"
        ),

        // ── Desserts ──
        ProductEntity(
            name = "Kue Cokelat",
            description = "Potongan kue cokelat lapis dengan frosting ganache",
            price = 25000.0,
            stock = 15,
            sku = "DST-001"
        ),
        ProductEntity(
            name = "Es Krim Scoop",
            description = "Es krim premium pilihan rasa vanilla, cokelat, atau stroberi",
            price = 15000.0,
            stock = 35,
            sku = "DST-002"
        )
    )
}
