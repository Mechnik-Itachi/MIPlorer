# MiXplorer reconstruction workspace

This repository is a private working area for analyzing the supplied MiXplorer Super APK and reconstructing a maintainable Android project from the material that can be recovered.

## First run

1. Keep this repository **Private**. The supplied APK is included under `input/` for personal analysis.
2. Upload the contents of this ZIP to the root of a new GitHub repository. Preserve the `.github/workflows/decompile.yml` path.
3. Open **Actions → Decompile APK → Run workflow**. The workflow runs JADX and Apktool on GitHub-hosted Linux; no PC or local Android build tools are required.
4. Open the completed workflow run and download the `MiXplorer-decompiled-*` artifact.

## What the workflow produces

- `output/jadx/` — best-effort Java decompilation from DEX.
- `output/apktool/` — decoded manifest/resources and Smali disassembly.

These are complementary outputs, not a recovered original Android Studio project. JADX may fail to reconstruct some methods or produce compilable Java. Apktool output preserves the bytecode-level representation more faithfully. We will inspect both before creating Gradle files or claiming the app can be rebuilt.

## Important

- Do not commit your private signing keystore or passwords. Add them later as GitHub Actions Secrets.
- Do not replace the original APK in `input/` until its provenance and version are clear.
- This workspace does not yet contain a buildable Gradle project. The next stage is to inspect the decoded manifest, resources, package structure, SDK levels, and dependencies, then build a project structure around verified facts.
