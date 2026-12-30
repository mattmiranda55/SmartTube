"""Makes the update feed (see AppVersionChecker) and the release notes."""
import glob
import json
import os
import re

name, tag, base_url = os.environ["NAME"], os.environ["TAG"], os.environ["BASE_URL"]
upstream_tag, code = os.environ["UPSTREAM_TAG"], int(os.environ["CODE"])
notes = os.environ.get("NOTES", "").strip()


def load(path):
    try:
        with open(path, encoding="utf-8") as f:
            data = json.load(f)
            return data if isinstance(data, dict) else {}
    except ValueError:
        return {}


old, upstream = load("old.json"), load("upstream.json")
old_package = old.pop("package", {})

urls = {}
for path in glob.glob("apks/*.apk"):
    file = os.path.basename(path)
    abi = re.search(r"_(universal|arm64-v8a|armeabi-v7a|x86)\.apk$", file).group(1)
    urls[abi] = f"{base_url}/{tag}/{file}"

changelog = [notes] if notes else []
if old_package.get("upstreamTag") != upstream_tag:
    version = upstream_tag.rstrip("s")
    changelog.append(f"SmartTube {version}")
    changelog += upstream.get(version, {}).get("changelog", [])
changelog = changelog or ["Fixes and improvements"]

package = {"downloadUrlList": [urls["universal"]], "upstreamTag": upstream_tag}
for abi in ("arm64-v8a", "armeabi-v7a", "x86"):
    package["downloadUrlList_" + abi] = [urls[abi]]

# The app shows changes of all versions since the installed one
recent = sorted(old.items(), key=lambda item: -item[1]["versionCode"])[:30]
feed = {"package": package, name: {"versionCode": code, "changelog": changelog}, **{k: v for k, v in recent if k != name}}

with open(os.environ["FEED_FILE"], "w", encoding="utf-8") as f:
    json.dump(feed, f, ensure_ascii=False, indent=2)
with open("notes.md", "w", encoding="utf-8") as f:
    f.write("\n".join(f"- {line}" for line in changelog))
    f.write(f"\n\nBased on [SmartTube {upstream_tag}](https://github.com/{os.environ['UPSTREAM']}/releases/tag/{upstream_tag}), built from {os.environ.get('GITHUB_SHA', '')}.\n")
