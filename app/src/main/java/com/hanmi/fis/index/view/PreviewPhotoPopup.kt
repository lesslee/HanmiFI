package com.hanmi.fis.index.view

import android.content.Context
import androidx.core.view.isVisible
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import coil.load
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.PopupPreviewPhotoBinding
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.widgets.EdgeToEdgeUtils
import com.hanmi.fis.index.record.entity.RecordMediaInfo
import com.hanmi.photoview.PhotoView
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.lxj.xpopup.impl.FullScreenPopupView

class PreviewPhotoPopup(
    context: Context,
    private val list: List<RecordMediaInfo>,
    private val currentPosition: Int = 0
) :
    FullScreenPopupView(context) {

    private lateinit var binding: PopupPreviewPhotoBinding

    private var isDelete = true

    private lateinit var imageAdapter: ImageAdapter

    private var onDeleteMedia: ((pop: PreviewPhotoPopup,item:RecordMediaInfo, position: Int) -> Unit)? = null


    constructor(context: Context, media: RecordMediaInfo) : this(context, listOf(media))


    override fun getImplLayoutId(): Int {
        return R.layout.popup_preview_photo
    }

    override fun onCreate() {
        super.onCreate()
        EdgeToEdgeUtils.applyEdgeToEdge(hostWindow, true)
        binding = PopupPreviewPhotoBinding.bind(popupImplView)


        binding.titleBar.rightView.isVisible = isDelete



        imageAdapter = ImageAdapter().apply { setData(list) }
        binding.viewPager.adapter = imageAdapter
        binding.viewPager.registerOnPageChangeCallback(object : OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val count=imageAdapter.itemCount
                if (count==0){
                    binding.titleBar.title=""
                }else{
                binding.titleBar.title = "${position + 1}/${imageAdapter.itemCount}"
                }
            }
        })
        binding.viewPager.currentItem = currentPosition

        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                this@PreviewPhotoPopup.dismiss()
            }

            override fun onRightClick(titleBar: TitleBar?) {
                super.onRightClick(titleBar)
                if (imageAdapter.itemCount == 0) return
                deletePhoto()


            }
        })


    }

    fun isDeletePhoto(delete: Boolean): PreviewPhotoPopup {
        isDelete = delete
        return this
    }

    private fun deletePhoto() {

        /*    XPopup.Builder(context).borderRadius(SizeUtils.dp2px(12f).toFloat()).asConfirm("删除提醒","确认要删除照片吗？"
            ) {
                val currentItemIndex=  binding.viewPager.currentItem
                imageAdapter.removeAt(currentItemIndex)
                onDeleteMedia?.invoke(currentItemIndex)
                binding.titleBar.title = "${binding.viewPager.currentItem + 1}/${imageAdapter.itemCount}"

            }.show()*/


        DialogXUtils.showMessageDialog(
            "确认要删除照片吗？",
            confirmText = "确定",
            cancelText = "取消",
            {
                val currentItemIndex = binding.viewPager.currentItem
              val item=  imageAdapter.getItem(currentItemIndex)?:return@showMessageDialog
                onDeleteMedia?.invoke(this,item, currentItemIndex)

            })
    }


    fun onDeleteMediaListener(block: (pop: PreviewPhotoPopup,item:RecordMediaInfo, position: Int) -> Unit): PreviewPhotoPopup {
        onDeleteMedia = block
        return this
    }


    fun deleteSuccess(position: Int) {
        if (position < 0 || position >= imageAdapter.itemCount) return

        imageAdapter.removeAt(position)
        binding.titleBar.title = "${binding.viewPager.currentItem + 1}/${imageAdapter.itemCount}"

    }


    private class ImageAdapter : HMAdapter<RecordMediaInfo>(R.layout.adapter_preview_image) {


        override fun onBindViewHolder(
            holder: QuickViewHolder,
            position: Int,
            item: RecordMediaInfo?
        ) {
            if (item == null) return

            holder.getView<PhotoView>(R.id.image).load(item.mediaPath)

        }

    }


}