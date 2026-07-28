SUMMARY     = "Setting files for agl-ivi-demo-plaform-flutter guest VM"
LICENSE     = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit systemd allarch

SRC_URI = "file://${QEMU_IMAGE}.conf"

S = "${UNPACKDIR}"

do_configure[noexec] = "1"
do_compile[noexec] = "1"

QEMU_IMAGE = "agl-ivi-demo-flutter-guest"
QEMU_UNIT = "agl-qemu-runner@${QEMU_IMAGE}.service"

VHOST_USER_QEMU_OPTS = ""
VHOST_USER_QEMU_OPTS:append = " -device vhost-user-rtc,chardev=rtc,id=rtc \
    -chardev socket,path=/run/vhost-user/rtc.sock,id=rtc"
VHOST_USER_QEMU_OPTS:append = " -device vhost-user-media-pci,chardev=media,id=media \
    -chardev socket,path=/run/vhost-user/media.sock,id=media"

do_install() {
    # Install template unit links
    install -d ${D}${systemd_system_unitdir}
    ln -sf agl-qemu-runner@.service ${D}${systemd_system_unitdir}/${QEMU_UNIT}
    install -d ${D}${systemd_system_unitdir}/multi-user.target.wants
    ln -sf ${systemd_system_unitdir}/${QEMU_UNIT} ${D}${systemd_system_unitdir}/multi-user.target.wants/${QEMU_UNIT}

    # Install conf file
    install -d ${D}${sysconfdir}/agl-qemu-runner
    install -m 0644 ${UNPACKDIR}/${QEMU_IMAGE}.conf ${D}${sysconfdir}/agl-qemu-runner/

    echo 'QEMU_EXTRA_OPT="${@' '.join(d.getVar('VHOST_USER_QEMU_OPTS').split())}"' \
    >> ${D}${sysconfdir}/agl-qemu-runner/${QEMU_IMAGE}.conf
    install -d ${D}${systemd_system_unitdir}/${QEMU_UNIT}.d
    cat <<-EOF > ${D}${systemd_system_unitdir}/${QEMU_UNIT}.d/vhost-device-rtc.conf
	[Unit]
	Requires=vhost-device-rtc.service
	After=vhost-device-rtc.service
	EOF
    install -d ${D}${systemd_system_unitdir}/${QEMU_UNIT}.d
    cat <<-EOF > ${D}${systemd_system_unitdir}/${QEMU_UNIT}.d/vhost-device-media.conf
	[Unit]
	Requires=vhost-device-media.service
	After=vhost-device-media.service
	EOF
}

FILES:${PN} += "${systemd_system_unitdir}"

RDEPENDS:${PN} += "agl-qemu-runner qemu-config-vmnet0"
