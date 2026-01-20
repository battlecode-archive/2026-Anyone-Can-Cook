#!/usr/bin/env bash
set -euo pipefail

usage() {
  echo "Usage: $(basename "$0") <folder-path> <commit-ish>"
  echo "Example: $(basename "$0") src 1a2b3c4d"
  exit 2
}

if [[ $# -ne 2 ]]; then
  usage
fi

folder="$1"
commit="$2"

# Must be in a git repo
git rev-parse --is-inside-work-tree >/dev/null 2>&1 || {
  echo "Error: not inside a git repository." >&2
  exit 1
}

# Verify commit-ish resolves
fullsha="$(git rev-parse --verify "${commit}^{commit}" 2>/dev/null)" || {
  echo "Error: '${commit}' is not a valid commit-ish." >&2
  exit 1
}
shortsha="$(git rev-parse --short "$fullsha")"

# Normalize folder path (remove trailing slash) and make it repo-relative
folder="${folder%/}"

# Ensure folder exists in that commit
if ! git cat-file -e "${fullsha}:${folder}" 2>/dev/null; then
  echo "Error: path '${folder}' does not exist at commit ${shortsha}." >&2
  exit 1
fi

# Destination is a sibling of the input folder
folder_parent="$(dirname "$folder")"
folder_base="$(basename "$folder")"

# Make a safe suffix for folder names
suffix="${shortsha}"
dest_base="${folder_base}-${suffix}"
dest="${folder_parent}/${dest_base}"

# If they passed a top-level folder, dirname returns "."
if [[ "$folder_parent" == "." ]]; then
  dest="${dest_base}"
fi

if [[ -e "$dest" ]]; then
  echo "Error: destination already exists: $dest" >&2
  exit 1
fi

mkdir -p "$dest"

# Export only that folder as it existed at the commit, into dest
# --prefix ensures contents land under dest/ even when archiving a subdir
git archive --format=tar --prefix="${dest%/}/" "$fullsha" "$folder" | tar -xf -

echo "Created: $dest"
echo "Source:  $folder @ ${shortsha} (${fullsha})"
