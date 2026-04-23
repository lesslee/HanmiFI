package com.hanmi.common.utils.picture

import android.content.Context
import com.luck.picture.lib.basic.PictureSelector
import com.luck.picture.lib.config.SelectMimeType
import com.luck.picture.lib.config.SelectModeConfig
import com.luck.picture.lib.entity.LocalMedia
import com.luck.picture.lib.interfaces.OnResultCallbackListener
import com.luck.picture.lib.language.LanguageConfig

object PictureUtils {

    fun open(
        context: Context,
        maxSelectNum: Int = 1,
        selectedList: List<LocalMedia>? = null,
        cancel:(()->Unit)?=null,
        block: (list: List<LocalMedia>) -> Unit
    ) {
        PictureSelector.create(context)
            .openGallery(SelectMimeType.ofImage())
            .setImageEngine(CoilImageEngine())
            .setSelectionMode(SelectModeConfig.SINGLE ) // 加上这一行
            .setMaxSelectNum(maxSelectNum)
            .isDirectReturnSingle(true)
            .setImageSpanCount(4)
            .setCompressEngine(CompressFileImageEngine())
            .setLanguage(LanguageConfig.CHINESE)
            .setSelectedData(selectedList)
            .forResult(object : OnResultCallbackListener<LocalMedia> {
                override fun onCancel() {
                    cancel?.invoke()
                }

                override fun onResult(result: ArrayList<LocalMedia>?) {
                    result?.let { images ->
                        block.invoke(images)
                    }
                }
            })
    }


}