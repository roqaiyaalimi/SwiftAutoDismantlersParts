package com.example.swiftautodismantlersparts

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.room.*
import com.example.swiftautodismantlersparts.ui.theme.SwiftAutoDismantlersPartsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.snapshots.SnapshotStateList


// I made this app for my husband's business, Swift Auto Parts & Dismantlers Limited,
// so that he should be able to buy junk cars and sell car parts.
// I started it for Assignment 3 and added features based on his needs.
// Customers can search for parts, use the cart, and request quotes.
// The owner can add, edit, and delete parts.
// In the future, I want to add online payments, order checkout,
// and a system to send quote requests directly to the owner.
// My tutor confirmed that these extra features are optional for this assignment,
// so I will add them later.


// I keep my app colours and contact details here.
private val Dark = Color(0xFF071E28)
private val Green = Color(0xFF008D47)
private val White = Color.White
private const val Phone = "+64220920595"
private const val Email = "roqaiyaalimi890@gmail.com"
private const val Address = "9A Newtown Street, Bromley, Christchurch"

// This starts my app and shows the home screen.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SwiftAutoDismantlersPartsTheme { AppHome() } }
    }
}

@Composable
// I use this for the green buttons on different screens.
private fun GreenButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Green)
    ) { Text(text, color = White) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// This gives my screens the same top bar, back button and layout.
private fun Page(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 19.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", color = White, fontSize = 30.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Dark)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
@Composable
// I keep track of which screen is open here.
fun AppHome() {
    var screen by remember { mutableStateOf("Home") }
    // I keep the cart items here so the parts and cart screens share them.
    val cartItems = remember { mutableStateListOf<CarPart>() }
    var showOwnerDialog by remember { mutableStateOf(false) }
    var ownerPassword by remember { mutableStateOf("") }
    // I show a simple password box before opening the owner screen and temprary password is 1234 if you want to check.
    if (showOwnerDialog) {
        AlertDialog(
            onDismissRequest = { showOwnerDialog = false },
            title = { Text("Owner Login") },
            text = {
                OutlinedTextField(
                    value = ownerPassword,
                    onValueChange = { ownerPassword = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (ownerPassword == "1234") {
                        showOwnerDialog = false
                        screen = "Owner"
                    }
                }) {
                    Text("Login")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOwnerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    val context = LocalContext.current
    // I ask for phone permission before making a call.
    val callLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_CALL, Uri.parse("tel:$Phone"))
                )
            } catch (_: Exception) {
                context.startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:$Phone"))
                )
            }
        }
    }
    val call: () -> Unit = {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_CALL, Uri.parse("tel:$Phone"))
                )
            } catch (_: Exception) {
                context.startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:$Phone"))
                )
            }
        } else {
            callLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }
    // I change screens when someone choose a button.
    when (screen) {
        "Parts" -> PartsScreen({ screen = "Home" }, { screen = "Cart" }, cartItems)
        "Cart" -> CartScreen( { screen = "Parts" },cartItems)
        "All" -> AllPartsScreen { screen = "Home" }
        "Quote" -> QuoteScreen { screen = "Home" }
        "Contact" -> ContactScreen { screen = "Home" }
        "Owner" -> OwnerScreen({ screen = "Add" }, { screen = "Manage" }, { screen = "Home" })
        "Add" -> InventoryScreen { screen = "Owner" }
        "Manage" -> InventoryListScreen { screen = "Owner" }
        else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(
                Modifier.fillMaxWidth().background(Dark).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Swift Auto Parts &", color = White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                Text("Dismantlers Limited", color = White, fontSize = 19.sp)
                Spacer(Modifier.height(45.dp))
                Text("Quality Used Car Parts", color = White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Find affordable parts for your vehicle or sell your unwanted car.", color = White)
                GreenButton("📞 Sell Your Damaged or Junk Car", onClick = call)
                Button(
                    onClick = { screen = "Parts" }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = White)
                ) { Text("🔎 Buy Car Parts", color = Color.Black) }
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Our Brands", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("See All", color = Green, modifier = Modifier.clickable { screen = "All" })
                }
                listOf("Toyota", "Honda", "Mazda", "Nissan", "Mitsubishi", "Suzuki").chunked(3).forEach { brands ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        brands.forEach { brand ->
                            Card(Modifier.weight(1f).clickable { screen = "Parts" }) {
                                Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val logo = when (brand) {
                                            "Toyota" -> R.drawable.toyota
                                            "Honda" -> R.drawable.honda
                                            "Mazda" -> R.drawable.mazda
                                            "Nissan" -> R.drawable.nissan
                                            "Mitsubishi" -> R.drawable.mitsubishi
                                            else -> R.drawable.suzuki
                                        }
                                        Image(
                                            painter = painterResource(logo),
                                            contentDescription = "$brand logo",
                                            modifier = Modifier.size(40.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                        Text(
                                            brand,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Text("Get the Best Offer for Your Junk Car!", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Have an unwanted, damaged or junk car? Turn it into CASH!\n" +
                        "We pay TOP CASH for cars in any condition! Get your FREE quote today!")
                GreenButton("Request a Quote") { screen = "Quote" }
                GreenButton("Contact Us") { screen = "Contact" }
                GreenButton("Owner Access") { ownerPassword = ""
                    showOwnerDialog = true }
            }
        }
    }
}
@Composable
// I show the business contact details and let customers open them.
fun ContactScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Page("Contact Us", onBack) {
        Text("Swift Auto Parts & Dismantlers Limited", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Contact Information")

        listOf("☎   Phone" to Phone, "✉   Email" to Email, "⌖   Location" to Address).forEach { (label, value) ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    val intent = when (label) {
                        "☎   Phone" -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:$value"))
                        "✉   Email" -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$value"))
                        else -> Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(value)}"))
                    }
                    if (intent.resolveActivity(context.packageManager) != null) context.startActivity(intent)
                },
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(label, fontWeight = FontWeight.Bold, color = Green)
                    Text(value)
                }
            }
        }
    }
}

@Composable
// I use these fields to collect details about a car for a quote.
fun QuoteScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var makeModel by remember { mutableStateOf("") }
    var registration by remember { mutableStateOf("") }
    var askingPrice by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Page("Request a Quote", onBack) {
        Text("Request a Quote", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Simply complete the form below, and our team will review your details and get back to you shortly with a FREE, no-obligation quote.")

        OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(location, { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(makeModel, { makeModel = it }, label = { Text("Make / Model") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(registration, { registration = it }, label = { Text("Registration Number") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(askingPrice, { askingPrice = it }, label = { Text("How Much Do You Want for Your Car?") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(message, { message = it }, label = { Text("Car Condition / Additional Details") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

        GreenButton("Submit", name.isNotBlank() && email.isNotBlank() && phone.isNotBlank() && message.isNotBlank()) {
            val quoteDetails = """
                Name: $name
                Email: $email
                Phone: $phone
                Location: $location
                Make / Model: $makeModel
                Registration: $registration
                Asking Price: $askingPrice
                Car Condition / Details: $message
            """.trimIndent()

            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$Email")
                putExtra(Intent.EXTRA_SUBJECT, "Car Quote Request - $name")
                putExtra(Intent.EXTRA_TEXT, quoteDetails)
            }

            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// I use this to let customers choose from a list
private fun ChoiceField(label: String, value: String, choices: List<String>, onChoose: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = value, onValueChange = {}, readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(text = { Text(choice) }, onClick = { onChoose(choice); expanded = false })
            }
        }
    }
}

@Composable
// here I let customers search by part name and vehicle details.
fun PartsScreen(onBack: () -> Unit, onCart: () -> Unit,
                cartItems: SnapshotStateList<CarPart>) {
    val context = LocalContext.current
    val dao = remember { CarPartDatabase.getDatabase(context).carPartDao() }
    val parts by dao.allParts().collectAsState(initial = emptyList())
    var partName by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(0) }
    // I only show matching parts that have quantity available, for now I have added some items for test only you can check in our brands and use them to search part.
    val matches = parts.filter {
        it.quantity > 0 && it.name.contains(partName, ignoreCase = true) &&
                it.make.equals(make, ignoreCase = true) &&
                it.model.equals(model, ignoreCase = true) && it.year == year
    }
    Page(if (step == 2) "Search Results" else "Find Car Parts", { if (step > 0) step-- else onBack() }) {
        Text("${step + 1} / 3    Part  →  Vehicle  →  Results", color = Green, fontWeight = FontWeight.Bold)
        if (step == 2) GreenButton("View Cart (${cartItems.size})") { onCart() }
        when (step) {
            0 -> {
                Text("What part are you looking for?", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                OutlinedTextField(partName, { partName = it }, label = { Text("Part Name") },
                    placeholder = { Text("e.g. Ignition Coil") }, modifier = Modifier.fillMaxWidth())
                GreenButton("Next", partName.isNotBlank()) { step = 1 }
            }
            1 -> {
                Text("Enter Your Vehicle Details", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                ChoiceField("Car Make", make, listOf("Toyota", "Honda", "Mazda", "Nissan", "Mitsubishi", "Suzuki", "Subaru")) {
                    make = it; model = ""
                }
                val models = when (make) {
                    "Toyota" -> listOf("Corolla", "Camry", "Hilux", "RAV4", "Yaris")
                    "Honda" -> listOf("Civic", "Accord", "Fit", "CR-V")
                    "Mazda" -> listOf("Axela", "Demio", "Atenza", "CX-5")
                    "Nissan" -> listOf("Tiida", "Note", "Navara", "X-Trail")
                    "Mitsubishi" -> listOf("Lancer", "Outlander", "Triton")
                    "Suzuki" -> listOf("Swift", "Vitara", "Alto")
                    "Subaru" -> listOf("Impreza", "Legacy", "Forester")
                    else -> emptyList()
                }
                ChoiceField("Car Model", model, models) { model = it }
                ChoiceField("Year", year, (2000..2026).map { it.toString() }.reversed()) { year = it }
                GreenButton("Search Parts", make.isNotBlank() && model.isNotBlank() && year.isNotBlank()) { step = 2 }
            }
            else -> {
                Text("Part: $partName", fontWeight = FontWeight.Bold)
                Text("Vehicle: $make $model $year")
                Text("${matches.size} result(s) found")
                if (matches.isEmpty()) Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        "No matching parts found",
                        modifier = Modifier.padding(20.dp)
                    )
                }
                matches.forEach { part ->
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = White)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(part.name, fontWeight = FontWeight.Bold)
                            Text("${part.make} ${part.model} ${part.year}")
                            Text("$${part.price}")
                            Text("In Stock", color = Green, fontWeight = FontWeight.Bold)
                            GreenButton("Add to Cart", cartItems.count { it.id == part.id } < part.quantity) {
                                cartItems.add(part)
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
// I show all parts that currently have stock.
fun AllPartsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { CarPartDatabase.getDatabase(context).carPartDao() }
    val parts by dao.allParts().collectAsState(initial = emptyList())
    Page("Available Parts", onBack) {
        Text("Available Car Parts", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        val available = parts.filter { it.quantity > 0 }
        if (available.isEmpty()) Text("No parts available yet")
        available.forEach { part ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(part.name, fontWeight = FontWeight.Bold)
                    Text("${part.make} ${part.model} ${part.year}")
                    Text("$${part.price}  •  In Stock", color = Green)
                }
            }
        }
    }
}
@Composable
// I show the items in the cart and calculate their prices.
fun CartScreen(onBack: () -> Unit, cartItems: SnapshotStateList<CarPart>) {
    Page("Shopping Cart", onBack) {
        Text("Your Cart", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        if (cartItems.isEmpty()) Text("Your cart is empty")

        cartItems.distinctBy { it.id }.forEach { part ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(part.name, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { cartItems.remove(part) }) { Text("−") }
                        Text("${cartItems.count { it.id == part.id }}")
                        TextButton(onClick = {
                            if (cartItems.count { it.id == part.id } < part.quantity) cartItems.add(part)
                        }) { Text("+") }
                    }
                    Text("${part.make} ${part.model} ${part.year}")
                    Text("NZ$${part.price} each")
                    Text("Subtotal: NZ$${part.price * cartItems.count { it.id == part.id }}")
                    TextButton(onClick = { cartItems.remove(part) }) {
                        Text("Remove from cart", color = Color.Red)
                    }
                }
            }
        }
// I add the prices of all items to get the total.
        Text("Total: NZ$${cartItems.sumOf { it.price }}",
            fontWeight = FontWeight.Bold)
        // I will connect this checkout button later tutor said too much details not required for this assignment.
        GreenButton("Proceed to Checkout", cartItems.isNotEmpty()) {
        }
    }
}
@Composable
// I use this screen to open the inventory options.
fun OwnerScreen(onAdd: () -> Unit, onManage: () -> Unit, onBack: () -> Unit) {
    Page("Owner Inventory", onBack) {
        Text("Prototype only: owner access is not secured.")
        GreenButton("Add Inventory", onClick = onAdd)
        GreenButton("Manage Inventory", onClick = onManage)
    }
}

@Composable
// I enter a new car part and save it in in the database here.
fun InventoryScreen(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    val context = LocalContext.current
    val dao = remember { CarPartDatabase.getDatabase(context).carPartDao() }
    val scope = rememberCoroutineScope()
    Page("Add Inventory", onBack) {
        Text("Add Car Part", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        OutlinedTextField(name, { name = it }, label = { Text("Part Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(make, { make = it }, label = { Text("Car Make") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(model, { model = it }, label = { Text("Car Model") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(year, { year = it }, label = { Text("Car Year") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(price, { price = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(quantity, { quantity = it }, label = { Text("Quantity") }, modifier = Modifier.fillMaxWidth())
        GreenButton("Save Part") {
            val p = price.toIntOrNull()
            val q = quantity.toIntOrNull()
            if (name.isNotBlank() && make.isNotBlank() && model.isNotBlank() && year.isNotBlank() &&
                p != null && p >= 0 && q != null && q >= 0) {
                scope.launch(Dispatchers.IO) { dao.insert(CarPart(name = name, make = make, model = model, year = year, price = p, quantity = q)) }
                onBack()
            }
        }
    }
}
@Composable
// I list saved parts here so they can be edited or deleted.
fun InventoryListScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { CarPartDatabase.getDatabase(context).carPartDao() }
    val parts by dao.allParts().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<CarPart?>(null) }
    Page(
        if (editing == null) "Manage Inventory" else "Edit Car Part",
        { if (editing != null) editing = null else onBack() }
    ) {
        if (editing == null) {
            Text("My Inventory", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            parts.forEach { part ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${part.name} - ${part.make} ${part.model} ${part.year}")
                        Text("Price: $${part.price}  •  Quantity: ${part.quantity}")
                        Text(if (part.quantity > 0) "In Stock" else "Sold Out")
                        Row {
                            Button(onClick = { editing = part }) { Text("Edit") }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = { scope.launch(Dispatchers.IO) { dao.deletePart(part.id) } }) {
                                Text(
                                    "Delete"
                                )
                            }
                        }
                    }
                }
            }
        }
        // I open the edit fields separately when a part is selected.
        editing?.let { part ->
            var name by remember(part.id) { mutableStateOf(part.name) }
            var make by remember(part.id) { mutableStateOf(part.make) }
            var model by remember(part.id) { mutableStateOf(part.model) }
            var year by remember(part.id) { mutableStateOf(part.year) }
            var price by remember(part.id) { mutableStateOf(part.price.toString()) }
            var quantity by remember(part.id) { mutableStateOf(part.quantity.toString()) }
            Text("Edit Car Part", fontWeight = FontWeight.Bold)
            OutlinedTextField(name, { name = it }, label = { Text("Part Name") })
            OutlinedTextField(make, { make = it }, label = { Text("Make") })
            OutlinedTextField(model, { model = it }, label = { Text("Model") })
            OutlinedTextField(year, { year = it }, label = { Text("Year") })
            OutlinedTextField(price, { price = it }, label = { Text("Price") })
            OutlinedTextField(quantity, { quantity = it }, label = { Text("Quantity") })
            GreenButton("Save Changes") {
                val p = price.toIntOrNull(); val q = quantity.toIntOrNull()
                if (name.isNotBlank() && make.isNotBlank() && model.isNotBlank() && year.isNotBlank() &&
                    p != null && p >= 0 && q != null && q >= 0) {
                    scope.launch(Dispatchers.IO) { dao.updatePart(part.id, name, make, model, year, p, q) }
                    editing = null
                }
            }
            Button(onClick = { editing = null }) { Text("Cancel") }
        }
    }
}

@Entity
// I store these details for each car part in my database.
data class CarPart(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val make: String,
    val model: String,
    val year: String,
    val price: Int,
    val quantity: Int
)
// I use these database function to add, read, update and delete parts.
@Dao
interface CarPartDao {
    @Insert
    fun insert(part: CarPart): Long

    @Query("SELECT * FROM CarPart")
    fun allParts(): Flow<List<CarPart>>

    @Query("UPDATE CarPart SET name = :name, make = :make, model = :model, year = :year, price = :price, quantity = :quantity WHERE id = :id")
    fun updatePart(
        id: Long,
        name: String,
        make: String,
        model: String,
        year: String,
        price: Int,
        quantity: Int
    )

    @Query("DELETE FROM CarPart WHERE id = :id")
    fun deletePart(id: Long)
}
// I set up the local Room database to save inventory on this device.
// External library: AndroidX Room, used to store car parts locally.
@Database(entities = [CarPart::class], version = 1)
abstract class CarPartDatabase : RoomDatabase() {
    abstract fun carPartDao(): CarPartDao

    companion object {
        @Volatile
        private var Instance: CarPartDatabase? = null
        fun getDatabase(context: Context): CarPartDatabase = Instance ?: synchronized(this) {
            Room.databaseBuilder(
                context.applicationContext,
                CarPartDatabase::class.java,
                "car_parts_database"
            )
                .build().also { Instance = it }
        }
    }
}
