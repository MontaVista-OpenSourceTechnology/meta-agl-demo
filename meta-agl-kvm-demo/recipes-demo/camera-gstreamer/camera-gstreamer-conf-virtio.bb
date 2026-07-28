SUMMARY = "VirtIO configuration for camera-gstreamer"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://camera-gstreamer-virtio.conf"

S = "${UNPACKDIR}"

do_install() {
    install -d ${D}${systemd_system_unitdir}/agl-app@camera-gstreamer.service.d

    install -m 0644 \
        ${UNPACKDIR}/camera-gstreamer-virtio.conf \
        ${D}${systemd_system_unitdir}/agl-app@camera-gstreamer.service.d/camera-gstreamer-virtio.conf
}

FILES:${PN} += " \
    ${systemd_system_unitdir}/agl-app@camera-gstreamer.service.d/camera-gstreamer-virtio.conf \
"

RDEPENDS:${PN} += "camera-gstreamer"
