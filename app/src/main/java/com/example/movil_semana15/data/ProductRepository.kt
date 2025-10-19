package com.example.movil_semana15.data




import com.example.movil_semana15.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object ProductRepository {

    private val db = FirebaseFirestore.getInstance()

    // Colección: users/{uid}/products
    private fun userProductsRef(userId: String) =
        db.collection("users")
            .document(userId)
            .collection("products")

    fun addProduct(userId: String, product: Product, onResult: (Boolean) -> Unit) {
        val docRef = userProductsRef(userId).document()
        val data = product.copy(id = docRef.id)

        docRef.set(data)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun updateProduct(userId: String, product: Product, onResult: (Boolean) -> Unit) {
        if (product.id.isBlank()) {
            onResult(false)
            return
        }

        userProductsRef(userId).document(product.id)
            .set(product)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun deleteProduct(userId: String, productId: String, onResult: (Boolean) -> Unit) {
        userProductsRef(userId).document(productId)
            .delete()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    // Escucha en tiempo real los productos de ese usuario
    fun listenProducts(
        userId: String,
        onProducts: (List<Product>) -> Unit
    ): ListenerRegistration {
        return userProductsRef(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onProducts(emptyList())
                    return@addSnapshotListener
                }

                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Product::class.java)
                }
                onProducts(list)
            }
    }
}
