import android.content.Context
import com.example.contactsapp.ContactItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Prefs(context: Context) {

    private val prefs = context.getSharedPreferences("contact_prefs", Context.MODE_PRIVATE)

    fun saveContacts(list: ArrayList<ContactItem>) {
        val gson = Gson()
        val json = gson.toJson(list)
        prefs.edit().putString("contact_list", json).apply()
    }

    fun getContacts(): ArrayList<ContactItem> {
        val json = prefs.getString("contact_list", null) ?: return ArrayList()
        val type = object : TypeToken<ArrayList<ContactItem>>() {}.type
        return Gson().fromJson(json, type)
    }
}
