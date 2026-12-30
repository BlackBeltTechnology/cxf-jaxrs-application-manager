## Tasks for cxf-jaxrs-application-manager

Part of feature: **karaf45-jakarta-runtime**

# cxf-jaxrs-application-manager (rank 1)

Change `karaf45-jakarta-runtime`. Build and test on JDK 21.

- [x] Apply findings F5 (classes), F6 of `findings.md` of `karaf45-jakarta-spike` (archived in the superproject). `patches/cxf-jaxrs-application-manager.patch` there shows the way; it is not production code
- [x] F5, own Karaf feature file for CXF 4.2.5: done in `karaf-features`, artifact `hu.blackbelt.karaf.features:apache-cxf-features`
- [x] Run `python openspec/changes/karaf45-jakarta-runtime/convert-jakarta.py <module>` from the superproject, in a commit of its own (design D2, D3)
- [x] Fix what is not mechanical: `Import-Package` ranges, SCR descriptors, library versions, changed APIs
- [x] Set `<revision>` in `pom.xml` from 0.7.1 to 1.0.0, keep a `-SNAPSHOT` suffix if there is one (design D5)
- [x] The module build passes, with the command from the agent prompt

