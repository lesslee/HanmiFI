package com.hanmi.mos.work.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.blankj.utilcode.util.SizeUtils

import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.BaseMultiItemAdapter
import com.luck.picture.lib.entity.LocalMedia

class ImageGridAdapter(private val maxImageCount: Int) :
    BaseMultiItemAdapter<LocalMedia>() {

    private val IMAGE_TYPE = 1
    private val BUTTON_TYPE = 0


    fun getMaxImageCount() = maxImageCount

    fun getImagesCount(): Int {
        val addBtnMedia = LocalMedia()
        addBtnMedia.id = -1
        val has=items.contains(addBtnMedia)
        return if (has){
            items.size-1
        }else{
            items.size
        }

    }
    fun getImageList():List<LocalMedia>{
        val list= mutableListOf<LocalMedia>()
        list.addAll(items)
        val addBtnMedia = LocalMedia()
        addBtnMedia.id = -1
        list.remove(addBtnMedia)
        return list
    }





    override fun addAll(collection: Collection<LocalMedia>) {


        super.addAll(getImagesCount(), collection)
        if (getImagesCount() >= maxImageCount) {
            removeAt(itemCount - 1)
        }
    }

    override fun removeAt(position: Int) {
        super.removeAt(position)
        if (getImagesCount() < maxImageCount) {

            val addBtnMedia = LocalMedia()
            addBtnMedia.id = -1
            if (!items.contains(addBtnMedia)) {
                add(addBtnMedia)
            }
        }


    }


    init {


        val addBtnMedia = LocalMedia()
        addBtnMedia.id = -1
        add(addBtnMedia)

        addItemType(IMAGE_TYPE, object : OnMultiItemAdapterListener<LocalMedia, QuickViewHolder> {
            override fun onBind(holder: QuickViewHolder, position: Int, item: LocalMedia?) {

                holder.getView<ImageView>(R.id.image).load(item?.realPath) {
                    transformations(RoundedCornersTransformation(SizeUtils.dp2px(6f).toFloat()))
                }
            }

            override fun onCreate(
                context: Context,
                parent: ViewGroup,
                viewType: Int
            ): QuickViewHolder {
                return QuickViewHolder(R.layout.adapter_image_item, parent)
            }

        })
            .addItemType(BUTTON_TYPE,
                object : OnMultiItemAdapterListener<LocalMedia, QuickViewHolder> {
                    override fun onBind(holder: QuickViewHolder, position: Int, item: LocalMedia?) {
                        holder.setImageResource(R.id.image, R.drawable.add_photo_icon)
                        holder.setGone(R.id.delete_photo, true)

                    }

                    override fun onCreate(
                        context: Context,
                        parent: ViewGroup,
                        viewType: Int
                    ): QuickViewHolder {
                        return QuickViewHolder(R.layout.adapter_image_item, parent)
                    }

                }).onItemViewType { position, list ->
                if (list[position].id == -1L) {
                    BUTTON_TYPE
                } else {
                    IMAGE_TYPE
                }
            }
    }


}