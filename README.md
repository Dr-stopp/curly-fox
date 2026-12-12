This branch contains implementation of project using **MapLibre**
The goal is to create a working template of UI, leaving the route drawing and DBMS operations

### What does it add? (So far)
- Project Implementation using MapLibre.
- For now, its activity_main implementation and project setup
- Really, this is meant to be a test to see if this file is accessible to everyone else. LMK ASAP!

### Things that were added
- actionbar.xml and options.xml
> Custom action bar (drop down menu). Implementation of dropdown buttons are under activity_main.java
- activity_main.xml, activity_main.java implementation and icons!
> - under activity_main.java, are commented onclick features where new instances for new pages (once made) can be hooked upto.
> - **Note**: The rendered street view is not saved locally on the device. Its cached- keep this in mind for performance (I dont care for now LOL)
> - This is strictly the only working activity instance that at the moment.
> - Managed to get MapLibre to render a street view of map
> - Using MapLibre's zoomBy feature, have working map zoom and zoom out buttons
> - For .xml file, Zoom ImageButtons are forcibly fitted into circles! (was annoying)
- strings
> - bunch of the hardcoded text has been moved to strings.
