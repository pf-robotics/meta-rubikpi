inherit module systemd

DESCRIPTION = "Setaku ToF Sensor Driver v2.0"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/${LICENSE};md5=801f80980d171dd6425610833a22dbe6"

LOCAL_DRV_SRC = "${TOPDIR}/../src/tof_cam_drv2"
S = "${WORKDIR}/tof_cam_drv2"

SRC_URI += "file://setaku-tof-v2.service"
SYSTEMD_SERVICE:${PN} = "setaku-tof-v2.service"
SYSTEMD_AUTO_ENABLE = "enable"
RDEPENDS:${PN} += "kmod"

# do not cache
do_unpack[nostamp] = "1"
do_unpack[cleandirs] = "${S}"
do_unpack[postfuncs] += "copy_local_driver_source"
copy_local_driver_source() {
    install -d ${S}
    cp -aL ${LOCAL_DRV_SRC}/. ${S}/
}

MAKE_TARGETS = "all"

do_module_signing[fakeroot] = "1"

do_install() {
    install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers
    install -m 0644 ${B}/easy_csi2_reader.ko -D ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/setaku-tof-v2.ko
    install -D -m 0644 ${WORKDIR}/setaku-tof-v2.service \
        ${D}/etc/systemd/system/setaku-tof-v2.service
    # enable the service for multi-user.target
    install -d ${D}/etc/systemd/system/multi-user.target.wants/
    ln -sf /etc/systemd/system/setaku-tof-v2.service \
        ${D}/etc/systemd/system/multi-user.target.wants/setaku-tof-v2.service
}

# Leave the .ko to kernel-module-split; ${PN} automatically depends on that package.
FILES:${PN} += "/etc/systemd/system/setaku-tof-v2.service"
FILES:${PN} += "/etc/systemd/system/multi-user.target.wants/setaku-tof-v2.service"
