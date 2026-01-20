#!/usr/bin/env bash
set -euo pipefail

usage() {
  echo "Usage: $(basename "$0") <folder-path> <commit-ish>"
  echo "Example: $(basename "$0") src/fettuccine ff5b38b"
  exit 2
}

if [[ $# -ne 2 ]]; then usage; fi

folder="${1%/}"
commit="$2"

git rev-parse --is-inside-work-tree >/dev/null 2>&1 || {
  echo "Error: not inside a git repository." >&2
  exit 1
}

fullsha="$(git rev-parse --verify "${commit}^{commit}" 2>/dev/null)" || {
  echo "Error: '${commit}' is not a valid commit-ish." >&2
  exit 1
}
shortsha="$(git rev-parse --short "$fullsha")"

# Ensure folder exists at commit
if ! git cat-file -e "${fullsha}:${folder}" 2>/dev/null; then
  echo "Error: path '${folder}' does not exist at commit ${shortsha}." >&2
  exit 1
fi

folder_parent="$(dirname "$folder")"
folder_base="$(basename "$folder")"

sanitize_java_token() {
  local s="$1"
  s="${s//-/_}"
  s="${s// /_}"
  s="$(printf "%s" "$s" | sed -E 's/[^A-Za-z0-9_]/_/g')"
  if [[ "$s" =~ ^[0-9] ]]; then
    s="_$s"
  fi
  printf "%s" "$s"
}

oldName="$(sanitize_java_token "$folder_base")"
newName="${oldName}_${shortsha}"

# Destination sibling folder (underscores, Java-safe)
dest_base="${folder_base}_${shortsha}"
dest="${folder_parent}/${dest_base}"
if [[ "$folder_parent" == "." ]]; then dest="$dest_base"; fi

if [[ -e "$dest" ]]; then
  echo "Error: destination already exists: $dest" >&2
  exit 1
fi

mkdir -p "$dest"

# Export folder at commit into dest/
git archive --format=tar --prefix="${dest%/}/" "$fullsha" "$folder" | tar -xf -

echo "Created: $dest"
echo "Rewriting Java root: $oldName  ->  $newName"

# Set env vars for perl
export OLD="$oldName"
export NEW="$newName"

# Rewrite package/import/module declarations in *.java
# Only rewrites when OLD is the root token and is followed by '.' or ';' or '{'
find "$dest" -type f -name '*.java' -print0 | xargs -0 perl -0777 -i -pe '
  my $old = $ENV{OLD};
  my $new = $ENV{NEW};

  # package OLD...;
  s/^(\s*package\s+)\Q$old\E(?=(?:[.;]))/$1$new/mg;

  # import OLD...; and import static OLD...;
  s/^(\s*import\s+(?:static\s+)?)(\Q$old\E)(?=(?:[.;]))/$1$new/mg;

  # module OLD {
  s/^(\s*module\s+)\Q$old\E(?=\s*\{)/$1$new/mg;
'

echo "Done."
echo "New module token: $newName"
