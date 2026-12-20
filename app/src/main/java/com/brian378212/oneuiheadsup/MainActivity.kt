package com.brian378212.oneuiheadsup

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.brian378212.oneuiheadsup.databinding.ActivityMainBinding
import com.brian378212.oneuiheadsup.databinding.ItemReminderCardBinding
import com.brian378212.oneuiheadsup.model.HeadsUpReminder
import com.brian378212.oneuiheadsup.notification.HeadsUpNotificationHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val reminders = mutableListOf<HeadsUpReminder>()
    private lateinit var adapter: ReminderAdapter

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        updatePermissionButton()
        if (granted) {
            Toast.makeText(this, "已開啟通知權限", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        HeadsUpNotificationHelper.ensureChannel(this)
        loadReminders()

        adapter = ReminderAdapter(
            items = reminders,
            onTrigger = { triggerReminder(it) },
            onDelete = { deleteReminder(it) }
        )

        binding.recyclerReminders.layoutManager = LinearLayoutManager(this)
        binding.recyclerReminders.adapter = adapter

        binding.btnRequestPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        binding.btnAddReminder.setOnClickListener {
            val title = binding.inputTitle.text?.toString()?.trim().orEmpty()
            val message = binding.inputMessage.text?.toString()?.trim().orEmpty()
            if (title.isEmpty()) {
                Toast.makeText(this, "請輸入提醒標題", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val item = HeadsUpReminder(
                id = (System.currentTimeMillis() and 0x7FFFFFFF).toInt(),
                title = title,
                message = message.ifEmpty { "抬頭看路，注意周遭環境" },
                category = "抬頭提醒"
            )
            reminders.add(0, item)
            saveReminders()
            adapter.notifyItemInserted(0)
            binding.recyclerReminders.scrollToPosition(0)
            binding.inputTitle.text?.clear()
            binding.inputMessage.text?.clear()
            updateEmptyState()
            triggerReminder(item)
        }

        binding.btnQuickTest.setOnClickListener {
            val sample = HeadsUpReminder(
                id = 1001,
                title = "抬頭注意前方",
                message = "One UI Heads-Up 測試通知：行走時請留意路況",
                category = "快速測試"
            )
            triggerReminder(sample)
        }

        updatePermissionButton()
        updateEmptyState()
    }

    override fun onResume() {
        super.onResume()
        updatePermissionButton()
    }

    private fun triggerReminder(reminder: HeadsUpReminder) {
        if (!HeadsUpNotificationHelper.hasNotificationPermission(this)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            Toast.makeText(this, "請先允許通知權限以顯示抬頭通知", Toast.LENGTH_SHORT).show()
            return
        }
        HeadsUpNotificationHelper.showHeadsUp(this, reminder)
    }

    private fun deleteReminder(reminder: HeadsUpReminder) {
        val index = reminders.indexOfFirst { it.id == reminder.id }
        if (index >= 0) {
            reminders.removeAt(index)
            saveReminders()
            adapter.notifyItemRemoved(index)
            updateEmptyState()
        }
    }

    private fun updatePermissionButton() {
        val needsPermission = !HeadsUpNotificationHelper.hasNotificationPermission(this)
        binding.btnRequestPermission.visibility = if (needsPermission) View.VISIBLE else View.GONE
    }

    private fun updateEmptyState() {
        binding.textEmpty.visibility = if (reminders.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadReminders() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        reminders.clear()
        reminders.addAll(HeadsUpReminder.decodeList(prefs.getString(KEY_REMINDERS, null)))
        if (reminders.isEmpty()) {
            reminders.add(
                HeadsUpReminder(
                    id = 1000,
                    title = "步行抬頭提醒",
                    message = "行走時避免低頭滑手機，注意路口安全",
                    category = "預設提醒"
                )
            )
        }
    }

    private fun saveReminders() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .putString(KEY_REMINDERS, HeadsUpReminder.encodeList(reminders))
            .apply()
    }

    private class ReminderAdapter(
        private val items: List<HeadsUpReminder>,
        private val onTrigger: (HeadsUpReminder) -> Unit,
        private val onDelete: (HeadsUpReminder) -> Unit
    ) : RecyclerView.Adapter<ReminderAdapter.ViewHolder>() {

        class ViewHolder(val binding: ItemReminderCardBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemReminderCardBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.binding.textCategory.text = item.category
            holder.binding.textTitle.text = item.title
            holder.binding.textMessage.text = item.message
            holder.binding.btnTriggerNow.setOnClickListener { onTrigger(item) }
            holder.binding.btnDelete.setOnClickListener { onDelete(item) }
        }

        override fun getItemCount(): Int = items.size
    }

    companion object {
        private const val PREFS_NAME = "oneui_heads_up_prefs"
        private const val KEY_REMINDERS = "reminders_json"
    }
}
