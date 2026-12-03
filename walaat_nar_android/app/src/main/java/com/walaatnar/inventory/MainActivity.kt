package com.walaatnar.inventory

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import java.text.DecimalFormat

class MainActivity : Activity() {

    private lateinit var db: InventoryDb
    private lateinit var access: UserAccess

    private var currentUser = ""
    private var currentName = ""
    private var currentRole = ""

    private val navy = Color.rgb(25, 43, 70)
    private val orange = Color.rgb(232, 112, 35)
    private val background = Color.rgb(246, 247, 250)
    private val muted = Color.rgb(105, 117, 135)
    private val green = Color.rgb(22, 140, 95)
    private val red = Color.rgb(190, 55, 55)
    private val fmt = DecimalFormat("#,##0.##")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = InventoryDb(this)
        access = UserAccess(this)
        access.createPermissionsTable()
        showLogin()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 16): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float = 15f,
        color: Int = navy,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
            textDirection = View.TEXT_DIRECTION_RTL
            setPadding(dp(3), dp(7), dp(3), dp(7))
        }
    }

    private fun button(
        value: String,
        action: () -> Unit,
        color: Int = orange
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = rounded(color, 13)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
    }

    private fun field(
        hintText: String,
        type: Int = InputType.TYPE_CLASS_TEXT
    ): EditText {
        return EditText(this).apply {
            hint = hintText
            inputType = type
            textSize = 15f
            setSingleLine(true)
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
            textDirection = View.TEXT_DIRECTION_RTL
            setTextColor(navy)
            setHintTextColor(muted)
            background = rounded(Color.WHITE, 12)
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }
    }

    private fun vertical(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
    }

    
private fun page(title: String): LinearLayout {
    val root = vertical()
    root.setPadding(dp(18), dp(18), dp(18), dp(20))
    root.setBackgroundColor(background)

    val header = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(navy, Color.rgb(39, 65, 99))
        ).apply { cornerRadius = dp(22).toFloat() }
        setPadding(dp(20), dp(20), dp(20), dp(20))
        elevation = dp(4).toFloat()
    }

    val brandRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val brand = text("ولعت نار", 18f, Color.WHITE, true)

    val badge = text("إدارة المخزون", 11f, orange, true).apply {
        gravity = Gravity.CENTER
        background = rounded(Color.WHITE, 10)
        setPadding(dp(10), dp(5), dp(10), dp(5))
    }

    brandRow.addView(brand, LinearLayout.LayoutParams(0, dp(34), 1f))
    brandRow.addView(badge, LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT, dp(34)
    ))

    header.addView(brandRow)
    header.addView(text(title, 25f, Color.WHITE, true))
    header.addView(text("نظام متابعة الأصناف وحركة المستودع", 12f, Color.rgb(218, 226, 237)))

    root.addView(header, matchWrap())
    return root
}


    private fun matchWrap() =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(13) }

private fun card(
    title: String,
    value: String,
    color: Int = navy
): LinearLayout {
    val box = vertical().apply {
        background = rounded(Color.WHITE, 18)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        elevation = dp(3).toFloat()
    }

    val accent = View(this).apply {
        background = rounded(color, 4)
    }

    box.addView(
        accent,
        LinearLayout.LayoutParams(dp(38), dp(4))
    )

    box.addView(text(title, 13f, muted, true))
    box.addView(text(value, 25f, color, true))

    return box
}



    private fun addButton(
    root: LinearLayout,
    label: String,
    color: Int = orange,
    action: () -> Unit
) {
    root.addView(button(label, action, color), matchWrap())
}

    private fun scrollPage(root: LinearLayout) {
        val scroll = ScrollView(this)
        scroll.isFillViewport = true
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun showLogin() {
        val root = page("مرحباً بك")
        root.gravity = Gravity.CENTER

        val panel = vertical().apply {
            background = rounded(Color.WHITE, 18)
            setPadding(dp(18), dp(20), dp(18), dp(20))
        }

        panel.addView(text("تسجيل الدخول", 21f, navy, true))
        panel.addView(text("أدخل بيانات حسابك للمتابعة", 13f, muted))

        val username = field("اسم المستخدم")
        val pin = field(
            "الرقم السري",
            InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_VARIATION_PASSWORD
        )

        panel.addView(username, matchWrap())
        panel.addView(pin, matchWrap())

        panel.addView(button("دخول", {
            val user = username.text.toString().trim()
            val result = db.login(user, pin.text.toString())

            if (result == null) {
                toast("اسم المستخدم أو الرقم السري غير صحيح")
            } else {
                currentUser = user
                currentName = result.first
                currentRole = result.second
                showHome()
            }
        }))

        panel.addView(text("حساب المدير التجريبي: admin / 1234", 12f, muted))
        root.addView(panel, matchWrap())

        scrollPage(root)
    }

    private fun showHome() {
        val root = page("لوحة التحكم")

        root.addView(text("أهلاً وسهلاً، $currentName", 17f, navy, true))
        root.addView(text("الصلاحية: $currentRole", 13f, muted))

        val items = db.items()
        val low = items.count { it.stock <= it.reorder }
        val total = items.sumOf { it.stock }

        val stats = GridLayout(this).apply {
            columnCount = 2
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val statsData = listOf(
            Triple("عدد الأصناف", db.itemCount().toString(), navy),
            Triple("تحتاج طلب", low.toString(), red),
            Triple("إجمالي الكميات", fmt.format(total), green),
            Triple("الأصناف المسجلة", items.size.toString(), orange)
        )

        statsData.forEach { data ->
            val box = card(data.first, data.second, data.third)
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            stats.addView(box, params)
        }

        root.addView(text("ملخص المستودع", 18f, navy, true))
                root.addView(stats, matchWrap())

        root.addView(text("⚠️ أصناف تحتاج إلى طلب", 18f, red, true))
        val lowItems = items.filter { it.stock <= it.reorder }.take(5)

        val lowBox = vertical().apply {
            background = rounded(Color.WHITE, 16)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            elevation = dp(2).toFloat()
        }

        if (lowItems.isEmpty()) {
            lowBox.addView(text("لا توجد أصناف تحتاج إلى طلب", 14f, green))
        } else {
            lowItems.forEach { item ->
                lowBox.addView(
                    text(
                        "${item.name}  •  المتبقي: ${fmt.format(item.stock)} ${item.unit}",
                        14f,
                        red
                    )
                )
            }
        }

        root.addView(lowBox, matchWrap())

        root.addView(text("إدارة العمليات", 18f, navy, true))

        if (access.hasPermission(currentUser, "can_view_inventory")) {
            addButton(root, "📦  الأصناف والمخزون") {
                showInventory()
            }
        }

        if (access.hasPermission(currentUser, "can_manage_purchases")) {
            addButton(root, "🧾  تسجيل مشتريات") {
                showPurchase()
            }
        }

        if (access.hasPermission(currentUser, "can_stock_out")) {
            addButton(root, "📤  صرف مواد من المستودع") {
                showStockOut()
            }
        }

        addButton(root, "⚙️  الإعدادات") {
            showSettings()
        }

        addButton(root, "🔄  تحديث لوحة التحكم") {
            showHome()
        }

   addButton(root, "🎨  تخصيص ألوان التطبيق", navy) {
    toast("إعداد تخصيص الألوان سيُضاف في المرحلة القادمة")
}

       addButton(root, "تسجيل الخروج", muted) {
    currentUser = ""
    currentName = ""
    currentRole = ""
    showLogin()
}

        root.addView(
            text("ولعت نار • نظام إدارة المخزون", 12f, muted)
        )

        scrollPage(root)
    }

    private fun showInventory() {
        if (!access.hasPermission(currentUser, "can_view_inventory")) {
            toast("ليس لديك صلاحية عرض المخزون")
            return
        }

        val root = page("الأصناف والمخزون")
        val search = field("ابحث باسم الصنف أو القسم")
        val list = vertical()
if (currentRole == "مدير النظام") {
    addButton(root, "➕ إضافة صنف جديد") {
        showItemForm()
    }
}
        root.addView(search, matchWrap())

        fun fill(query: String = "") {
            list.removeAllViews()

            val filtered = db.items().filter {
                it.name.contains(query, true) ||
                    it.category.contains(query, true)
            }

            if (filtered.isEmpty()) {
                list.addView(text("لا توجد أصناف مطابقة", 15f, muted))
            }

            filtered.forEach { item ->
                val low = item.stock <= item.reorder
                val box = vertical().apply {
                    background = rounded(Color.WHITE, 15)
                    setPadding(dp(14), dp(10), dp(14), dp(10))
                    elevation = dp(1).toFloat()
                }

                box.addView(text(item.name, 16f, navy, true))
                box.addView(text("${item.category} • ${item.unit}", 12f, muted))
                box.addView(
                    text(
                        "الرصيد: ${fmt.format(item.stock)}",
                        16f,
                        if (low) red else green,
                        true
                    )
                )
                box.addView(
                    text("حد إعادة الطلب: ${fmt.format(item.reorder)}", 12f, muted)
                )
if (currentRole == "مدير النظام") {
    addButton(box, "✏️ تعديل الصنف", navy) {
        showItemForm(item)
    }
}
                if (low) {
                    box.addView(text("⚠ يحتاج إلى إعادة طلب", 12f, red, true))
                }

                list.addView(box, matchWrap())
            }
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                fill(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        fill()

        val scroll = ScrollView(this)
        scroll.addView(list)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        addButton(root, "رجوع إلى لوحة التحكم") {
            showHome()
        }

        setContentView(root)
    }
private fun showItemForm(item: Item? = null) {
    val root = page(if (item == null) "إضافة صنف جديد" else "تعديل الصنف")

    val name = field("اسم الصنف")
    val category = field("القسم")
    val unit = field("الوحدة: حبة / كيلو / كرتون")
    val price = field(
        "سعر الوحدة",
        InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    )
    val openingStock = field(
        "الرصيد الافتتاحي للصنف الجديد",
        InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    )
    val reorder = field(
        "حد إعادة الطلب",
        InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    )

    if (item != null) {
        name.setText(item.name)
        category.setText(item.category)
        unit.setText(item.unit)
        price.setText(item.price.toString())
        reorder.setText(item.reorder.toString())
        openingStock.hint = "الرصيد الحالي: ${fmt.format(item.stock)}"
    }

    root.addView(name, matchWrap())
    root.addView(category, matchWrap())
    root.addView(unit, matchWrap())
    root.addView(price, matchWrap())

    if (item == null) {
        root.addView(openingStock, matchWrap())
    } else {
        root.addView(
            text("الرصيد الحالي: ${fmt.format(item.stock)} (لن يتغير)", 13f, muted)
        )
    }

    root.addView(reorder, matchWrap())

    addButton(root, "حفظ الصنف") {
        val itemName = name.text.toString().trim()
        val itemCategory = category.text.toString().trim()
        val itemUnit = unit.text.toString().trim()
        val itemPrice = price.text.toString().toDoubleOrNull()
        val itemReorder = reorder.text.toString().toDoubleOrNull()
        val itemOpening = openingStock.text.toString().toDoubleOrNull() ?: 0.0

        if (itemName.isBlank() || itemCategory.isBlank() ||
            itemUnit.isBlank() || itemPrice == null ||
            itemPrice < 0 || itemReorder == null ||
            itemReorder < 0 || itemOpening < 0
        ) {
            toast("أكمل البيانات وأدخل أرقاماً صحيحة")
            return@addButton
        }

        val saved = if (item == null) {
            db.addItem(
                itemName,
                itemCategory,
                itemUnit,
                itemPrice,
                itemOpening,
                itemReorder
            )
        } else {
            db.updateItem(
                item.id,
                itemName,
                itemCategory,
                itemUnit,
                itemPrice,
                itemReorder
            )
        }

        if (saved) {
            toast(if (item == null) "تمت إضافة الصنف" else "تم تعديل الصنف")
            showInventory()
        } else {
            toast("تعذر الحفظ. تأكد من عدم تكرار اسم الصنف")
        }
    }

    addButton(root, "إلغاء والعودة") {
        showInventory()
    }

    scrollPage(root)
}
    private fun itemPicker(callback: (Item) -> Unit) {
        val data = db.items()

        AlertDialog.Builder(this)
            .setTitle("اختر الصنف")
            .setItems(data.map { it.name }.toTypedArray()) { _, which ->
                callback(data[which])
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showPurchase() {
        if (!access.hasPermission(currentUser, "can_manage_purchases")) {
            toast("ليس لديك صلاحية تسجيل المشتريات")
            return
        }

        var selected: Item? = null

        val root = page("تسجيل فاتورة شراء")
        val selectedText = text("لم يتم اختيار صنف", 14f, muted)

        addButton(root, "اختيار الصنف") {
            itemPicker {
                selected = it
                selectedText.text = "الصنف المحدد: ${it.name}"
            }
        }

        root.addView(selectedText, matchWrap())

        val qty = field(
            "الكمية",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        val price = field(
            "سعر الوحدة قبل الضريبة",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        val invoice = field("رقم الفاتورة")
        val method = field("طريقة الدفع: نقداً / شبكة / آجل")

        root.addView(qty, matchWrap())
        root.addView(price, matchWrap())
        root.addView(invoice, matchWrap())
        root.addView(method, matchWrap())

        addButton(root, "حفظ المشتريات") {
            val quantity = qty.text.toString().toDoubleOrNull()
            val unitPrice = price.text.toString().toDoubleOrNull()

            if (selected == null || quantity == null ||
                quantity <= 0 || unitPrice == null || unitPrice < 0
            ) {
                toast("اختر الصنف وأدخل كمية وسعراً صحيحين")
            } else {
                db.addPurchase(
                    selected!!.id,
                    quantity,
                    unitPrice,
                    null,
                    method.text.toString().ifBlank { "غير محدد" },
                    invoice.text.toString(),
                    currentUser
                )

                val total = quantity * unitPrice * 1.15
                toast("تم حفظ المشتريات. الإجمالي مع ضريبة 15%: ${fmt.format(total)} ريال")
                showHome()
            }
        }

        addButton(root, "إلغاء والعودة") {
            showHome()
        }

        scrollPage(root)
    }

    private fun showStockOut() {
        if (!access.hasPermission(currentUser, "can_stock_out")) {
            toast("ليس لديك صلاحية صرف المواد")
            return
        }

        var selected: Item? = null

        val root = page("صرف مواد من المستودع")
        val selectedText = text("لم يتم اختيار صنف", 14f, muted)

        addButton(root, "اختيار الصنف") {
            itemPicker {
                selected = it
                selectedText.text =
                    "الصنف: ${it.name} • الرصيد: ${fmt.format(it.stock)}"
            }
        }

        root.addView(selectedText, matchWrap())

        val qty = field(
            "الكمية المصروفة",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        val type = field("نوع الحركة: استهلاك / تالف / تحويل")
        val reason = field("المستلم أو سبب الصرف")

        root.addView(qty, matchWrap())
        root.addView(type, matchWrap())
        root.addView(reason, matchWrap())

        addButton(root, "حفظ عملية الصرف") {
            val quantity = qty.text.toString().toDoubleOrNull()

            if (selected == null || quantity == null || quantity <= 0) {
                toast("اختر الصنف وأدخل كمية صحيحة")
            } else if (quantity > selected!!.stock) {
                toast("الكمية المطلوبة أكبر من الرصيد المتاح")
            } else {
                db.addStockOut(
                    selected!!.id,
                    quantity,
                    type.text.toString().ifBlank { "استهلاك" },
                    reason.text.toString(),
                    currentUser
                )

                toast("تم تسجيل عملية الصرف بنجاح")
                showHome()
            }
        }

        addButton(root, "إلغاء والعودة") {
            showHome()
        }

        scrollPage(root)
    }

    private fun showSettings() {
        val root = page("الإعدادات")

        root.addView(text("إعدادات الحساب وإدارة المستخدمين", 16f, muted))

        addButton(root, "🔐 تغيير كلمة المرور") {
            showChangePassword()
        }

        if (access.hasPermission(currentUser, "can_manage_users")) {
            addButton(root, "👤 إضافة مستخدم جديد") {
                showAddUser()
            }

            addButton(root, "🛡️ إدارة صلاحيات المستخدمين") {
                showUserPermissions()
            }

            addButton(root, "📋 قائمة المستخدمين") {
                val users = access.users()
                AlertDialog.Builder(this)
                    .setTitle("المستخدمون")
                    .setItems(users.toTypedArray(), null)
                    .setPositiveButton("إغلاق", null)
                    .show()
            }

            addButton(root, "تفعيل أو تعطيل مستخدم") {
                showManageUserStatus()
            }
        }

        addButton(root, "رجوع إلى لوحة التحكم") {
            showHome()
        }

        scrollPage(root)
    }

    private fun showChangePassword() {
        val root = page("تغيير كلمة المرور")

        val oldPassword = field(
            "كلمة المرور الحالية",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        )
        val newPassword = field(
            "كلمة المرور الجديدة",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        )
        val confirmPassword = field(
            "تأكيد كلمة المرور الجديدة",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        )

        root.addView(oldPassword, matchWrap())
        root.addView(newPassword, matchWrap())
        root.addView(confirmPassword, matchWrap())

        addButton(root, "حفظ كلمة المرور") {
            val old = oldPassword.text.toString()
            val new = newPassword.text.toString()

            if (new.length < 4) {
                toast("كلمة المرور يجب ألا تقل عن 4 خانات")
            } else if (new != confirmPassword.text.toString()) {
                toast("تأكيد كلمة المرور غير مطابق")
            } else {
                val changed = access.changePassword(
                    currentUser,
                    old,
                    new
                )

                if (changed) {
                    toast("تم تغيير كلمة المرور بنجاح")
                    showSettings()
                } else {
                    toast("كلمة المرور الحالية غير صحيحة")
                }
            }
        }

        addButton(root, "رجوع") {
            showSettings()
        }

        scrollPage(root)
    }

    private fun showAddUser() {
        if (!access.hasPermission(currentUser, "can_manage_users")) {
            toast("ليس لديك صلاحية إدارة المستخدمين")
            return
        }

        val root = page("إضافة مستخدم جديد")

        val username = field("اسم المستخدم باللغة الإنجليزية")
        val fullName = field("الاسم الكامل")
        val password = field(
            "كلمة المرور",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        )

        val role = Spinner(this)
        val roles = listOf("محاسب", "أمين مستودع")
        role.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            roles
        )

        root.addView(username, matchWrap())
        root.addView(fullName, matchWrap())
        root.addView(password, matchWrap())
        root.addView(text("الدور الوظيفي", 14f, navy, true))
        root.addView(role, matchWrap())

        addButton(root, "إنشاء المستخدم") {
            val user = username.text.toString().trim()
            val name = fullName.text.toString().trim()
            val pin = password.text.toString()
if (user.isBlank() || name.isBlank() || pin.length < 4) {
                toast("أدخل جميع البيانات واجعل كلمة المرور 4 خانات على الأقل")
            } else {
                val selectedRole = roles[role.selectedItemPosition]

                val created = access.addUser(
                    user,
                    name,
                    pin,
                    selectedRole
                )

                if (created) {
                    access.setPermissions(
                        user,
                        true,
                        selectedRole == "محاسب",
                        selectedRole == "أمين مستودع",
                        false
                    )

                    toast("تم إنشاء المستخدم بنجاح")
                    showSettings()
                } else {
                    toast("تعذر إنشاء المستخدم. ربما اسم المستخدم مستخدم مسبقاً")
                }
            }
        }

        addButton(root, "رجوع") {
            showSettings()
        }

        scrollPage(root)
    }

    private fun showUserPermissions() {
        if (!access.hasPermission(currentUser, "can_manage_users")) {
            toast("ليس لديك صلاحية إدارة المستخدمين")
            return
        }

        val users = access.users().filter {
            !it.startsWith("admin -")
        }

        if (users.isEmpty()) {
            toast("لا يوجد مستخدمون آخرون")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("اختر المستخدم")
            .setItems(users.toTypedArray()) { _, which ->
                val username = users[which].substringBefore(" -")

                val permissions = arrayOf(
                    "عرض المخزون",
                    "إدارة المشتريات",
                    "صرف المواد",
                    "إدارة المستخدمين"
                )

                val columns = arrayOf(
                    "can_view_inventory",
                    "can_manage_purchases",
                    "can_stock_out",
                    "can_manage_users"
                )

                val checked = BooleanArray(columns.size) { index ->
                    access.hasPermission(username, columns[index])
                }

                AlertDialog.Builder(this)
                    .setTitle("صلاحيات: $username")
                    .setMultiChoiceItems(
                        permissions,
                        checked
                    ) { _, index, isChecked ->
                        checked[index] = isChecked
                    }
                    .setPositiveButton("حفظ الصلاحيات") { _, _ ->
                        access.setPermissions(
                            username,
                            checked[0],
                            checked[1],
                            checked[2],
                            checked[3]
                        )
                        toast("تم حفظ الصلاحيات")
                    }
                    .setNegativeButton("إلغاء", null)
                    .show()
            }
            .setNegativeButton("رجوع") { _, _ ->
                showSettings()
            }
            .show()
    }

    private fun showManageUserStatus() {
        if (!access.hasPermission(currentUser, "can_manage_users")) {
            toast("ليس لديك صلاحية إدارة المستخدمين")
            return
        }

        val users = access.users().filter {
            !it.startsWith("admin -")
        }

        if (users.isEmpty()) {
            toast("لا يوجد مستخدمون آخرون")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("اختر المستخدم")
            .setItems(users.toTypedArray()) { _, which ->
                val username = users[which].substringBefore(" -")

                AlertDialog.Builder(this)
                    .setTitle("إدارة المستخدم: $username")
                    .setMessage("هل تريد تفعيل المستخدم أم تعطيله؟")
                    .setPositiveButton("تفعيل") { _, _ ->
                        val result = access.setUserActive(username, true)
                        toast(if (result) "تم تفعيل المستخدم" else "تعذر التفعيل")
                    }
                    .setNegativeButton("تعطيل") { _, _ ->
                        val result = access.setUserActive(username, false)
                        toast(if (result) "تم تعطيل المستخدم" else "تعذر التعطيل")
                    }
                    .setNeutralButton("إلغاء", null)
                    .show()
            }
            .setNegativeButton("رجوع", null)
            .show()
    }
}
