package com.hanmi.common.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContract


class SimpleActivityResultContracts private constructor() {

    open class TakePicture : ActivityResultContract<Uri, Uri>() {
        private var pictureUri: Uri? = null

        override fun createIntent(context: Context, input: Uri): Intent {
            pictureUri = input
            return Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                .putExtra(MediaStore.EXTRA_OUTPUT, input)
        }

        final override fun parseResult(resultCode: Int, intent: Intent?): Uri {


            if (pictureUri==null) {
                return Uri.EMPTY
            }
            return if (resultCode == Activity.RESULT_OK) pictureUri!! else Uri.EMPTY

        }
    }




}