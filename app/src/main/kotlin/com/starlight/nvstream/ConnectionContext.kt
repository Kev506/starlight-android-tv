package com.starlight.nvstream

import com.starlight.nvstream.http.ComputerDetails.AddressTuple
import com.starlight.utils.StreamLocation
import java.security.cert.X509Certificate
import javax.crypto.SecretKey

data class ConnectionContext (

    var serverAddress: AddressTuple,
    var rtspSessionUrl: String? = null,
    var isNvidiaServerSoftware: Boolean = false,
    var serverCert: X509Certificate?,
    var connListener: NvConnectionListener? = null,
    var serverAppVersion: String? = null,
    var serverGfeVersion: String? = null,
    var streamConfig: StreamingConfiguration,
    var riKey: SecretKey,
    var serverCodecModeSupport: Int = 0,
    var riKeyId: Int,
    var negotiatedWidth: Int = 0,
    var negotiatedHeight: Int = 0,
    var negotiatedHdr: Boolean = false,
    var negotiatedRemoteStreaming: StreamLocation = StreamLocation.LOCAL,
    var negotiatedPacketSize: Int = 0,
    var videoCapabilities: Int = 0,
    var httpsPort: Int

)