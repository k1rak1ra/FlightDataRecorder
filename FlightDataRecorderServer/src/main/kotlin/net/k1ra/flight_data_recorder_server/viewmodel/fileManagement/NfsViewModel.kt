package net.k1ra.flight_data_recorder_server.viewmodel.fileManagement

import com.emc.ecs.nfsclient.nfs.NfsCreateMode
import com.emc.ecs.nfsclient.nfs.NfsSetAttributes
import com.emc.ecs.nfsclient.nfs.io.Nfs3File
import com.emc.ecs.nfsclient.nfs.io.NfsFileInputStream
import com.emc.ecs.nfsclient.nfs.io.NfsFileOutputStream
import com.emc.ecs.nfsclient.nfs.nfs3.Nfs3
import com.emc.ecs.nfsclient.rpc.CredentialUnix
import net.k1ra.flight_data_recorder_server.utils.Constants
import java.io.ByteArrayOutputStream
import java.io.IOException

object NfsViewModel {
    private val nfsServer by lazy {
        Nfs3(Constants.NFS_SERVER_ADDR, Constants.NFS_EXPORT_ROOT, CredentialUnix(0, 0, null), 3)
    }

    private fun resolveTarget(name: String): Nfs3File {
        val current = Nfs3File(nfsServer, "/")
        if (!current.exists()) error("NFS export root not found: ${Constants.NFS_EXPORT_ROOT}")


        val parent = Nfs3File(current, Constants.NFS_ASSETS_DIR)
        if (!parent.exists()) error("NFS assets dir not found: ${Constants.NFS_ASSETS_DIR}")

        return Nfs3File(parent, name)
    }

    fun putFile(name: String, bytes: ByteArray) {
        val file = resolveTarget(name)

        file.create(NfsCreateMode.UNCHECKED, NfsSetAttributes(), null)
        file.mode = 0x00080 or 0x00100

        NfsFileOutputStream(file).use { output ->
            output.write(bytes)
            output.flush()
        }
    }

    fun fileExists(name: String): Boolean {
        return resolveTarget(name).exists()
    }

    fun deleteFile(name: String) {
        val file = resolveTarget(name)
        if (!file.exists()) throw IOException("NFS file does not exist: $name")

        file.mode = 0x00080 or 0x00100
        file.delete()
    }

    fun getFile(name: String): ByteArray {
        val file = resolveTarget(name)
        if (!file.exists()) throw IOException("NFS file does not exist: $name")

        file.mode = 0x00080 or 0x00100

        val buffer = ByteArray(8 * 1024)
        val output = ByteArrayOutputStream()
        NfsFileInputStream(file).use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                output.write(buffer, 0, read)
            }
        }
        return output.toByteArray()
    }
}