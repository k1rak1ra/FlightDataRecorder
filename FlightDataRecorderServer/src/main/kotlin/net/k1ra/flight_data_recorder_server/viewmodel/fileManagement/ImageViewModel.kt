package net.k1ra.flight_data_recorder_server.viewmodel.fileManagement

import net.k1ra.flight_data_recorder_server.utils.Constants
import net.k1ra.flight_data_recorder_server.viewmodel.aws.S3ViewModel

object ImageViewModel {
    suspend fun store(data: ByteArray, name: String) : String? {
        return if (isNfsConfigured()) {
            NfsViewModel.putFile(name, data)
            "${Constants.BASEURL}/webapi/image/$name"
        } else {
            S3ViewModel.uploadToBucket(data, name)
            "https://${Constants.S3_BUCKET_NAME}.s3.${Constants.S3_REGION}.amazonaws.com/$name"
        }
    }

    suspend fun delete(name: String) {
        try {
            if (isNfsConfigured()) {
                NfsViewModel.deleteFile(name)
            } else {
                S3ViewModel.deleteFromBucket(name)
            }
        } catch (_: Exception) {
            //Ignore, file might not exist or something
        }
    }

    //Prioritize NFS, use S3 otherwise
    fun isNfsConfigured() : Boolean {
        return Constants.NFS_SERVER_ADDR != null && Constants.NFS_EXPORT_ROOT != null && Constants.NFS_ASSETS_DIR != null && Constants.BASEURL != null
    }
}