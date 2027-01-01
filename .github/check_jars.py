"""Check the release jars Gradle staged in build/release, and print the mod's version for CI.

There are two jars, one per loader, for each Minecraft version that has a file in versions/.
"""

import json
from pathlib import Path
import re
import tomllib
import zipfile


ROOT = Path(__file__).resolve().parents[1]
MOD_ID = "scryhatfathoms"
LOADERS = ("fabric", "neoforge")
MAIN_CLASS = "com/scryhat/fathoms/Fathoms.class"


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def properties(path):
    lines = path.read_text(encoding="utf-8").splitlines()
    return dict(line.split("=", 1) for line in lines if "=" in line and not line.lstrip().startswith("#"))


def check(minecraft):
    """Check the jars for one Minecraft version."""
    props = properties(ROOT / "gradle.properties") | properties(ROOT / f"versions/{minecraft}.properties")
    mc, version = props["minecraft_version"], props["mod_version"]
    require(mc == minecraft, f"versions/{minecraft}.properties is for another version")
    require(re.fullmatch(r"\d+\.\d+\.\d+", version), f"Expected a version like 1.2.3: {version}")
    folder = ROOT / "build/release" / mc
    jars = {loader: folder / f"{MOD_ID}_{mc}_{loader}_{version}.jar" for loader in LOADERS}
    require(set(folder.glob("*.jar")) == set(jars.values()), f"Expected exactly {[j.name for j in jars.values()]} in {folder}")
    for loader, path in jars.items():
        with zipfile.ZipFile(path) as jar:
            require(jar.testzip() is None and MAIN_CLASS in jar.namelist(), f"Not the mod's jar: {path}")
            if loader == "fabric":
                meta = json.loads(jar.read("fabric.mod.json"))
                deps = meta["depends"]
                expected = {"minecraft": "~" + mc, "fabricloader": ">=" + props["fabric_loader_version"],
                            "fabric-api": ">=" + props["fabric_api_version"], "java": ">=" + props["java_version"]}
            else:
                file = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
                meta = {"id": file["mods"][0]["modId"], "version": file["mods"][0]["version"]}
                deps = {dep["modId"]: dep["versionRange"] for dep in file["dependencies"][MOD_ID]}
                expected = {"minecraft": f"[{mc},{props['next_minecraft_version']})",
                            "neoforge": f"[{props['neoforge_version']},)"}
            require(meta["id"] == MOD_ID and meta["version"] == version and deps == expected,
                    f"Wrong metadata in {path}: {deps}")
    return version


if __name__ == "__main__":
    versions = {check(path.stem) for path in sorted((ROOT / "versions").glob("*.properties"))}
    require(len(versions) == 1, f"Expected one version: {versions}")
    print(f"version={versions.pop()}")
