package com.example.contactsapp

import Prefs
import android.annotation.SuppressLint
import android.os.Bundle
import android.os.SystemClock
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.recyclerview.widget.GridLayoutManager
import com.example.contactsapp.databinding.ActivityMainBinding
import com.example.contactsapp.databinding.BottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlin.toString
import androidx.core.content.edit
import com.example.contactsapp.databinding.ItemBinding


class HomeActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    private lateinit var bottomBinding: BottomSheetBinding
    private lateinit var bottomSheetDialog: BottomSheetDialog
    private lateinit var bindingItem: ItemBinding

    lateinit var prefs: Prefs
    lateinit var contactList: ArrayList<ContactItem>

    private lateinit var adapter: HomeAdapter
    private var startTime = 0L
    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()

        startTime = SystemClock.uptimeMillis()

        splashScreen.setKeepOnScreenCondition {
            val elapsed = SystemClock.uptimeMillis() - startTime

            elapsed < 2000
        }

        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = Prefs(this)
        contactList = prefs.getContacts()
        adapter = HomeAdapter(contactList)


        //  اعمل inflate للـ BottomSheet مع ViewBinding
        bottomBinding = BottomSheetBinding.inflate(layoutInflater)
        bindingItem = ItemBinding.inflate(layoutInflater)
        //  جهز الـ BottomSheetDialog وخليه ياخد الـ root من الـ binding
        bottomSheetDialog = BottomSheetDialog(this, R.style.TransparentBottomSheetDialog)
        bottomSheetDialog.setContentView(bottomBinding.root)

        binding.recyclerView.layoutManager = GridLayoutManager(this, 2) // عرض عنصرين في كل صف
        binding.recyclerView.adapter = adapter
        adapter.setContactList(contactList)


        //  افتح الـ BottomSheet لما تدوس على زرار الـ fab
        binding.fab.setOnClickListener {
            bottomSheetDialog.show()
        }




        bottomBinding.EnButton.setOnClickListener {
            validate(bottomBinding, bottomSheetDialog)

        }


    }

    override fun onResume() {
        super.onResume()

        // Retrieving stored data from SharedPreferences
        // SharedPreferences استرجاع البايانات من
        val sharedPreferences = getSharedPreferences("UserPreferences", MODE_PRIVATE)
        val savedNameEt = sharedPreferences.getString("user_name_ed", "")
        val savedEmailEt = sharedPreferences.getString("user_email_ed", "")
        val savedPhoneEt = sharedPreferences.getString("user_phone_ed", "")

        val savedName = sharedPreferences.getString("user_name", "")
        val savedEmail = sharedPreferences.getString("user_email", "")
        val savedPhone = sharedPreferences.getString("user_phone", "")


        /*
//        val contactItem = ContactItem(
//            name = savedName.toString(),
//            email = savedEmail.toString(),
//            phone = savedPhone.toString()
//        )
//        contactItem.name = savedName.toString()
//        contactItem.email = savedEmail.toString()
//        contactItem.phone = savedPhone.toString()

         */

        // Populating EditText fields with stored data
        // ملئ الحقول بالبيانات المخزنه
        bottomBinding.edName.editText?.setText(savedNameEt)
        bottomBinding.edEmail.editText?.setText(savedEmailEt)
        bottomBinding.edNumber.editText?.setText(savedPhoneEt)
        bindingItem.tvName.text = savedName
        bindingItem.tvEmail.text = savedEmail
        bindingItem.tvPhoneNumber.text = savedPhone
        updateUi()


    }

    override fun onPause() {
        super.onPause()
        // Storing data in SharedPreferences
        // SharedPreferences تخزين البيانات في ال
        val sharedPreferences = getSharedPreferences("UserPreferences", MODE_PRIVATE)
        sharedPreferences.edit {

            // Retrieving user input and saving it
            // استرجاع بيانات المستخدم وحفظها
            putString("user_name_ed", bottomBinding.edName.editText?.text.toString())
            putString("user_email_ed", bottomBinding.edEmail.editText?.text.toString())
            putString("user_phone_ed", bottomBinding.edNumber.editText?.text.toString())
            putString("user_name", bindingItem.tvName.text.toString())
            putString("user_email", bindingItem.tvEmail.text.toString())
            putString("user_phone", bindingItem.tvPhoneNumber.text.toString())
            prefs.saveContacts(contactList)


        }

    }

    fun updateUi() {
        if (contactList.isEmpty()) {
            binding.lottieView.visibility = View.VISIBLE
        } else
            binding.lottieView.visibility = View.GONE

    }

    fun upDateUiBottomSheet(
        bottomBinding: BottomSheetBinding,
    ) {
        bottomBinding.edName.editText?.text?.clear()
        bottomBinding.edEmail.editText?.text?.clear()
        bottomBinding.edNumber.editText?.text?.clear()
        bottomBinding.edName.editText?.clearFocus()
        bottomBinding.edEmail.editText?.clearFocus()
        bottomBinding.edNumber.editText?.clearFocus()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun validate(
        bottomBinding: BottomSheetBinding,
        bottomSheetDialog: BottomSheetDialog
    ) {
        val name = bottomBinding.editName.text.toString().trim()
        val email = bottomBinding.edEmail.editText?.text.toString().trim()
        val number = bottomBinding.edNumber.editText?.text.toString().trim()

        var isValid = true


        // validate name
        if (name.isEmpty()) {
            bottomBinding.edName.error = "Name required"
            isValid = false
        } else if (name.length < 3) {
            bottomBinding.edName.error = "The name is less than three letters"
            isValid = false
        } else {
            bottomBinding.edName.error = null

        }


        // validate email

        if (email.isEmpty()) {
            bottomBinding.edEmail.error = "Email required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            bottomBinding.edEmail.error = "Invalid email"
            isValid = false
        } else {
            bottomBinding.edEmail.error = null

        }

        // validate number

        if (number.isEmpty()) {
            bottomBinding.edNumber.error = "Number required"
            isValid = false
        } else if (number.length < 11) {
            bottomBinding.edNumber.error = "Invalid number"
            isValid = false
        } else
            bottomBinding.edNumber.error = null

        if (isValid) {
            val contact = ContactItem(
                name = name,
                email = email,
                phone = number
            )
            adapter.addNewItem(contact)
            adapter.notifyDataSetChanged()
            updateUi()
            upDateUiBottomSheet(bottomBinding)
            Toast.makeText(this, "Data entered successfully ✅", Toast.LENGTH_SHORT).show()
            bottomSheetDialog.dismiss()

        }
    }


}


