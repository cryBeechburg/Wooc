package com.example.wooc.dialog

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.Window
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.example.wooc.R

class TwoButtonDialog(context: Context) {
    private val dialog: Dialog = Dialog(context)
    private val tvTitle: TextView
    private val tvMessage: TextView
    private val btnLeft: AppCompatButton
    private val btnRight: AppCompatButton

    private var cancelable = true
    private var cancelOnTouchOutside = true


    init {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_two_buttons, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        tvTitle = view.findViewById(R.id.tv_title)
        tvMessage = view.findViewById(R.id.tv_message)
        btnLeft = view.findViewById(R.id.btn_left)
        btnRight = view.findViewById(R.id.btn_right)
    }

    fun setTitle(title: String): TwoButtonDialog {
        tvTitle.text = title
        return this
    }

    fun setMessage(message: String): TwoButtonDialog {
        tvMessage.text = message
        return this
    }

    fun setButtonText(leftText: String, rightText: String): TwoButtonDialog {
        btnLeft.text = leftText
        btnRight.text = rightText
        return this
    }

    fun setLeftButton(text: String, listener: (() -> Unit)? = null): TwoButtonDialog {
        btnLeft.text = text
        btnLeft.setOnClickListener {
            listener?.invoke()
            dismiss()
        }
        return this
    }

    fun setRightButton(text: String, listener: (() -> Unit)? = null): TwoButtonDialog {
        btnRight.text = text
        btnRight.setOnClickListener {
            listener?.invoke()
            dismiss()
        }
        return this
    }

    fun setOnDismissListener(listener: () -> Unit): TwoButtonDialog {
        dialog.setOnDismissListener { listener() }
        return this
    }

    fun show() {
        dialog.setCancelable(cancelable)
        dialog.setCanceledOnTouchOutside(cancelOnTouchOutside)
        dialog.show()
    }

    fun dismiss() {
        dialog.dismiss()
    }

    fun isShowing(): Boolean = dialog.isShowing


    fun setCancelable(value: Boolean): TwoButtonDialog {
        cancelable = value
        return this
    }

    fun setCancelOnTouchOutside(value: Boolean): TwoButtonDialog {
        cancelOnTouchOutside = value
        return this
    }

    companion object {
        fun create(
            context: Context,
            title: String = "提示",
            message: String = "",
            leftText: String = "取消",
            rightText: String = "确定",
            onLeftClick: (() -> Unit)? = null,
            onRightClick: (() -> Unit)? = null,
            cancelable: Boolean = true,
            cancelOnTouchOutside: Boolean = true
        ): TwoButtonDialog {
            return TwoButtonDialog(context)
                .setTitle(title)
                .setMessage(message)
                .setButtonText(leftText, rightText)
                .setLeftButton(leftText, onLeftClick)
                .setRightButton(rightText, onRightClick)
                .setCancelable(cancelable)
                .setCancelOnTouchOutside(cancelOnTouchOutside)
        }

        fun showConfirmDialog(
            context: Context,
            title: String = "提示",
            message: String,
            confirmText: String = "确定",
            cancelText: String = "取消",
            onConfirm: (() -> Unit)? = null,
            onCancel: (() -> Unit)? = null
        ) {
            TwoButtonDialog(context)
                .setTitle(title)
                .setMessage(message)
                .setLeftButton(cancelText, onCancel)
                .setRightButton(confirmText, onConfirm)
                .show()
        }

        fun showDownloadSubmitDialog(
            context: Context,
            title: String = "提示",
            message: String,
            onDownload: (() -> Unit)? = null,
            onSubmit: (() -> Unit)? = null
        ) {
            TwoButtonDialog(context)
                .setTitle(title)
                .setMessage(message)
                .setLeftButton("下载", onDownload)
                .setRightButton("提交", onSubmit)
                .show()
        }
    }
}