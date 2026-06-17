# PIDAR Metadata Plugin for XNAT

An XNAT 1.9 plugin that adds a **"Metadata from PIDAR"** panel to the project report page, automatically pulling and displaying key metadata fields from a CSV or JSON file stored in each project's resources — with a direct link back to the corresponding dataset on [PIDAR](https://pidar.hpc4ai.unito.it/).

## What it does

This plugin overrides XNAT's default project report screen (`XDATScreen_report_xnat_projectData.vm`) to inject a metadata summary panel directly on the project landing page. When a user opens a project in XNAT, the panel:

1. Looks for files in the project's `metadata` resource folder (`/data/projects/{projectId}/resources/metadata/files`).
2. Prefers the newest `.csv` file; if none exists, falls back to the newest `.json` file.
3. Parses the file and extracts a fixed set of fields.
4. Renders them as simple label/value rows in the panel.
5. If a numeric Dataset ID is found, adds a **"Link to PIDAR"** button pointing to `https://pidar.hpc4ai.unito.it/Datasets/Details/{id}`.

If no metadata file is present, the panel shows "No Metadata." If the file can't be fetched or parsed, an error message is shown instead.

## Fields displayed

The panel looks for these exact keys in the metadata file and shows only the ones that are present and non-empty:

| Displayed Label    | Expected Key in CSV/JSON                |
|---------------------|------------------------------------------|
| Dataset ID           | `Dataset: Dataset ID`                    |
| Species              | `In Vivo: Species`                       |
| Organ/Tissue         | `In Vivo: Organ/Tissue`                  |
| Disease Model        | `In Vivo: Disease model`                 |
| Imaging Modality     | `Study Component: Imaging modality`      |
| Sample Size          | `In Vivo: Sample size`                   |

**Key names must match exactly** (including capitalization and punctuation) for a field to be picked up.

### CSV format

A single header row followed by one data row, e.g.:

```csv
Dataset: Dataset ID,In Vivo: Species,In Vivo: Organ/Tissue,In Vivo: Disease model,Study Component: Imaging modality,In Vivo: Sample size
1042,Mouse,Brain,Glioblastoma,MRI,12
```

### JSON format

A single object, or an array containing one object, with the same keys:

```json
{
  "Dataset: Dataset ID": "1042",
  "In Vivo: Species": "Mouse",
  "In Vivo: Organ/Tissue": "Brain",
  "In Vivo: Disease model": "Glioblastoma",
  "Study Component: Imaging modality": "MRI",
  "In Vivo: Sample size": "12"
}
```

Only the first row (CSV) or first object (JSON array) is used — the panel always shows a single dataset's metadata per project.

## Installation

1. Build or download the plugin jar: `pidar-metadata-plugin-1.0-xpl.jar`.
2. Copy it into your XNAT instance's plugins directory, e.g.:
   ```bash
   cp pidar-metadata-plugin-1.0-xpl.jar /data/xnat/home/plugins/
   ```
3. Restart XNAT (Tomcat) so the plugin is picked up:
   ```bash
   systemctl restart tomcat9
   ```
4. Confirm it loaded by checking **Administer → Plugin Settings** in the XNAT UI, or by checking the Tomcat logs for `pidarMetadataPlugin`.

## Usage

For each project where you want metadata displayed:

1. Go to the project in XNAT.
2. Open **Manage Files** and create (or use) a resource folder named exactly `metadata`.
3. Upload a CSV or JSON file following the format above into that folder.
4. Reload the project's main page — the **Metadata from PIDAR** panel will appear automatically below the project summary tabs and fetch the file's contents.

No further configuration is required; the panel is read-only and updates automatically whenever the metadata file in that folder changes (it always picks the most recently modified one).

## Requirements

- XNAT 1.9.x
- The logged-in user must have read access to the project's resources (the panel fetches data using the user's existing XNAT session/credentials).

## Notes

- This plugin is based on the [xnat-template-plugin](https://bitbucket.org/xnatx/xnat-template-plugin) starter structure; the plugin class itself (`XnatTemplatePlugin`) is intentionally minimal — all the logic lives in the overridden Velocity template.
- Built and tested against XNAT 1.9.0.
