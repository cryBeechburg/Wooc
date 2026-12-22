package com.example.wooc.fragment

import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.wooc.LoginActivity
import com.example.wooc.Wooc
import com.example.wooc.databinding.FragmentProfileBinding
import com.example.wooc.network.RetrofitClient
import com.example.wooc.util.TokenManager
import com.example.wooc.dialog.TwoButtonDialog
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
    }

    private fun setupUI() {
        val username = TokenManager.getUsername(requireContext()) ?: "用户"
        binding.tvUsername.text = username

        val studentNum = TokenManager.getStudentNum(requireContext())
        if (!studentNum.isNullOrEmpty()) {
            binding.tvStudentInfo.text = "学号: $studentNum"
        } else {
            binding.tvStudentInfo.visibility = View.GONE
        }

        binding.tvVersion.text = "v${getVersionName()}"

        binding.btnLogout.setOnClickListener {
            val mobToken = TokenManager.getToken(Wooc.context)?:""
            AlertDialog.Builder(requireContext())
                .setTitle("退出登录")
                .setMessage("确定要退出登录吗？")
                .setPositiveButton("确定") { _, _ ->
                    lifecycleScope.launch {
                        try {
                            RetrofitClient.apiService2.logout(mobToken)
                        } catch (e: Exception) {
                            Log.e("退出登录异常", e.toString())
                        }
                        TokenManager.clearToken(requireContext())
                        TokenManager.clearDeviceId(requireContext())
                        Intent(requireContext(), LoginActivity::class.java).also { intent ->
                            intent.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }
                    }
                }
                .setNegativeButton("取消", null)
                .show()
        }

        binding.btnAbout.setOnClickListener {
            TwoButtonDialog.create(
                context = requireContext(),
                title = "关于",
                message = "Wooc v ${getVersionName()}\n免费的就是最贵的\n需要定制其他应用,请加TG:@WireCoCo",
                leftText = "确定",
                rightText = "取消",
                onLeftClick = {},
                onRightClick = {}
            ).show()
        }
    }

    private fun getVersionName(): String {
        return try {
            val packageInfo: PackageInfo = requireContext().packageManager
                .getPackageInfo(requireContext().packageName, 0)
            packageInfo.versionName ?: "1.0"
        } catch (e: PackageManager.NameNotFoundException) {
            "1.0"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}