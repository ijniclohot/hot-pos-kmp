package com.example.myapplication.util

object Constants {
    const val DEFAULT_TAX_RATE = 0.10 // 10%
    const val DEFAULT_CURRENCY = "Rp "

    // Authentication
    const val DEFAULT_USERNAME = "admin"
    const val DEFAULT_PASSWORD = "123456"
    const val DEFAULT_EMAIL = "admin@pos.com"

    // Navigation Routes
    const val ROUTE_LOGIN = "login"
    const val ROUTE_MAIN = "main"
    const val ROUTE_PRODUCTS = "products"
    const val ROUTE_PRODUCTS_DETAIL = "products/{productId}"
    const val ROUTE_PRODUCTS_FORM = "products_form"
    const val ROUTE_PRODUCTS_EDIT = "products_edit/{productId}"
    const val ROUTE_ORDERS = "orders"
    const val ROUTE_ORDER_DETAIL = "order_detail/{orderId}"
    const val ROUTE_CHECKOUT = "checkout"
    const val ROUTE_INVOICE = "invoice/{orderId}"
    const val ROUTE_INVENTORY = "inventory"
    const val ROUTE_PRODUCT_OPTIONS = "product_options/{productId}"

    // Order Status
    const val ORDER_STATUS_PENDING = "PENDING"
    const val ORDER_STATUS_COMPLETED = "COMPLETED"
    const val ORDER_STATUS_CANCELLED = "CANCELLED"

    // Payment Methods
    const val PAYMENT_CASH = "CASH"
    const val PAYMENT_CARD = "CARD"
    const val PAYMENT_ONLINE = "ONLINE"
}

