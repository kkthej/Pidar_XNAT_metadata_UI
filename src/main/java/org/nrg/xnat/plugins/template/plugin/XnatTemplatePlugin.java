package org.nrg.xnat.plugins.template.plugin;

import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XnatPlugin;
import org.springframework.context.annotation.ComponentScan;

@XnatPlugin(
        value = "pidarMetadataPlugin",
        name = "PIDAR Metadata Panel"
)
@ComponentScan({})
@Slf4j
public class XnatTemplatePlugin {
    public XnatTemplatePlugin() {
        log.info("Loading PIDAR Metadata Panel plugin");
    }
}
