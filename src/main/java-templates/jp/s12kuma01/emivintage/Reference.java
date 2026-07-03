package {{ package }};

/**
 * Build-time constants stamped by blossom. Do not edit values here; change them
 * in gradle.properties.
 */
public class Reference {
    private Reference() {}

    public static final String MOD_ID = "{{ mod_id }}";
    public static final String MOD_NAME = "{{ mod_name }}";
    public static final String VERSION = "{{ mod_version }}";

}
