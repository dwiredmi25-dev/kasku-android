package com.example.kasku.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.kasku.R
import com.example.kasku.databinding.BottomSheetPhotoBinding
import com.example.kasku.databinding.FragmentProfileBinding
import com.example.kasku.reminder.ReminderScheduler
import com.example.kasku.util.ThemeManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ProfileFragment : Fragment() {

    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!

    private val uid: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

    private var cameraUri: Uri? = null

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                ReminderScheduler.enable(requireContext())
            } else {
                setSwitch(false)
                _b?.let { Snackbar.make(it.root, R.string.notif_denied, Snackbar.LENGTH_LONG).show() }
            }
        }

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
            if (ok) cameraUri?.let { saveAndShow(it) }
        }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) saveAndShow(uri)
        }

    private val switchListener = CompoundButton.OnCheckedChangeListener { _, checked ->
        if (checked) {
            if (needsPermission()) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else ReminderScheduler.enable(requireContext())
        } else {
            ReminderScheduler.disable(requireContext())
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _b = FragmentProfileBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        b.tvEmail.text = FirebaseAuth.getInstance().currentUser?.email.orEmpty()

        // Avatar: huruf pertama email, atau foto jika sudah dipasang
        b.tvAvatar.text = (FirebaseAuth.getInstance().currentUser?.email?.firstOrNull() ?: 'K')
            .uppercase()
        showAvatar()
        b.avatarContainer.setOnClickListener { showPhotoSheet() }

        // Jika izin dicabut lewat pengaturan sistem, anggap pengingat mati.
        val on = ReminderScheduler.isEnabled(requireContext()) && !needsPermission()
        setSwitch(on)

        b.switchDark.isChecked = ThemeManager.isDark(requireContext())
        b.switchDark.setOnCheckedChangeListener { _, checked ->
            ThemeManager.set(requireContext(), checked)
        }

        b.btnLogout.setOnClickListener {
            ReminderScheduler.disable(requireContext())
            FirebaseAuth.getInstance().signOut()
            startActivity(
                Intent(requireContext(), LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }

    // ---------- FOTO PROFIL ----------

    private fun showPhotoSheet() {
        val ctx = requireContext()
        val dialog = BottomSheetDialog(ctx)
        val sheet = BottomSheetPhotoBinding.inflate(layoutInflater)
        dialog.setContentView(sheet.root)

        val hasPhoto = ProfilePhotoStore.exists(ctx, uid)
        sheet.rowRemove.visibility = if (hasPhoto) View.VISIBLE else View.GONE
        sheet.dividerRemove.visibility = if (hasPhoto) View.VISIBLE else View.GONE

        sheet.rowCamera.setOnClickListener {
            dialog.dismiss()
            launchCamera()
        }
        sheet.rowGallery.setOnClickListener {
            dialog.dismiss()
            pickImage.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        sheet.rowRemove.setOnClickListener {
            dialog.dismiss()
            ProfilePhotoStore.delete(ctx, uid)
            showAvatar()
        }
        dialog.show()
    }

    private fun launchCamera() {
        val ctx = requireContext()
        val dir = File(ctx.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "camera_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        cameraUri = uri
        takePicture.launch(uri)
    }

    private fun saveAndShow(uri: Uri) {
        val appCtx = requireContext().applicationContext
        val id = uid
        viewLifecycleOwner.lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) { ProfilePhotoStore.save(appCtx, id, uri) }
            if (ok) showAvatar()
            else Toast.makeText(appCtx, R.string.photo_save_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAvatar() {
        val bmp = ProfilePhotoStore.load(requireContext(), uid)
        if (bmp != null) {
            b.ivAvatar.setImageBitmap(bmp)
            b.ivAvatar.visibility = View.VISIBLE
            b.tvAvatar.visibility = View.INVISIBLE
        } else {
            b.ivAvatar.setImageDrawable(null)
            b.ivAvatar.visibility = View.GONE
            b.tvAvatar.visibility = View.VISIBLE
        }
    }

    // ---------- PENGINGAT ----------

    private fun setSwitch(on: Boolean) {
        val sw = _b?.switchReminder ?: return
        sw.setOnCheckedChangeListener(null)
        sw.isChecked = on
        sw.setOnCheckedChangeListener(switchListener)
    }

    private fun needsPermission(): Boolean =
        Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                    requireContext(), Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}