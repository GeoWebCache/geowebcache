#!/bin/bash

# error out if any statements fail
set -e

function usage() {
  echo "$0 notes <tag> [<gt.release>]"
  echo "$0 build <tag> <branch> <gt.release>"
  echo "$0 deploy <tag>"
  echo "$0 publish <tag> <branch>"
  echo
  echo " notes   : Print RELEASE_NOTES.md section for <tag>, listing commits since the previous release"
  echo "           (<gt.release> defaults to gt.version from pom.xml)"
  echo " build   : Build <tag> from <branch> with GeoTools <gt.release> on release branch <tag>.x, and push tag"
  echo " deploy  : Deploy <tag> to the maven repository, for downstream builds"
  echo " publish : Upload <tag> to SourceForge, revert release commit, and merge back into <branch>"
  echo
  echo "Examples:"
  echo " $0 notes 2.1.0 36.0"
  echo " $0 build 2.1.0 main 36.0"
  echo " $0 deploy 2.1.0"
  echo " SF_USER=jive $0 publish 2.1.0 2.1.x"
  echo
  echo "Environment variables:"
  echo " MAVEN_FLAGS : Flags used in calls to mvn"
  echo " GIT_USER    : Git username used for commits"
  echo " GIT_EMAIL   : Git email used for commits"
  echo " SF_USER     : SourceForge username used by publish"
  echo " SKIP_TESTS  : Skips tests during build"
  echo " SKIP_TAG    : Skips push of tag and release branch during build"
  echo " SKIP_UPLOAD : Skips upload to SourceForge during publish"
}

command=$1
tag=$2

case "$command:$#" in
  notes:2|notes:3|build:4|deploy:2|publish:3) ;;
  *) usage; exit 1 ;;
esac

if [[ ! "$tag" =~ ^[0-9]+\.[0-9]+(\.[0-9]+|-[A-Za-z0-9]+)$ ]]; then
  echo "$tag is not a valid release tag"
  exit 1
fi

cd `git rev-parse --show-toplevel`
. build/functions

dist=distribution/$tag
SF_PATH=/home/frs/project/geowebcache/geowebcache

if [ ! -z $GIT_USER ]; then
  git config user.name "$GIT_USER"
  git config user.email "$GIT_EMAIL"
fi

# notes_section <title> <commits>
# prints a markdown section listing <commits>, if any
function notes_section() {
  if [ ! -z "$2" ]; then
    echo
    echo "### $1"
    echo
    echo "$2" | sed 's/^/- /'
  fi
}

case "$command" in
  notes)
    previous=`git describe --tags --abbrev=0 --match '[0-9]*' HEAD 2>/dev/null` || true
    gt=${3:-`get_property gt.version`}
    series=`echo $tag | sed 's/^\([0-9]*\.[0-9]*\).*/\1/'`.x
    commits=`git log --no-merges --format=%s ${previous:-HEAD}..HEAD \
      | grep -v '^Revert "\|^Release \|^Advance \|^Updated version\|^Updated release notes' \
      | sed 's/^\[Backport [^]]*\] //'` || true
    updates=`echo "$commits" | grep -i '^bump\|^upgrade\|^update .* to\|^chore(deps)'` || true
    fixes=`echo "$commits" | grep -v -i '^bump\|^upgrade\|^update .* to\|^chore(deps)' | grep -i 'fix'` || true
    improvements=`echo "$commits" | grep -v -i '^bump\|^upgrade\|^update .* to\|^chore(deps)' | grep -v -i 'fix'` || true
    case "$tag" in
      *-RC*) description="Release candidate for the $series series" ;;
      *-M*) description="Milestone release for the $series series" ;;
      *.0) description="Initial release of the $series series" ;;
      *) description="Maintenance release of the $series series" ;;
    esac
    echo "## GeoWebCache $tag (`date +%Y-%m-%d`)"
    echo
    echo "$description, built against GeoTools ${gt%-SNAPSHOT}."
    notes_section Improvements "$improvements"
    notes_section Fixes "$fixes"
    notes_section Updates "$updates"
    ;;
  build)
    branch=$3
    gt=$4
    if [[ "$gt" == *-SNAPSHOT ]]; then
      echo "GeoTools $gt is not a release"
      exit 1
    fi
    git fetch origin $branch
    git switch -C $tag.x FETCH_HEAD
    if ! has_release_notes $tag; then
      echo "$NOTES on $branch has no heading for $tag, add one using: $0 notes $tag $gt"
      exit 1
    fi
    echo "building $tag from $branch with GeoTools $gt"
    set_property revision $tag
    set_property gt.version $gt

    make -C documentation/en/user clean html
    mvn $MAVEN_FLAGS -f $POM clean install ${SKIP_TESTS:+-DskipTests}
    mvn $MAVEN_FLAGS -f $POM assembly:attached
    rm -rf $dist
    mkdir -p $dist
    cp geowebcache/target/release/*.zip $dist

    git commit -am "Release $tag"
    git tag -f $tag
    if [ -z $SKIP_TAG ]; then
      git push -f origin refs/tags/$tag refs/heads/$tag.x
    fi
    echo "build complete, artifacts available in $dist"
    ;;
  deploy)
    git fetch origin +refs/tags/$tag:refs/tags/$tag
    git switch --detach $tag
    mvn $MAVEN_FLAGS -f $POM clean deploy -DskipTests
    ;;
  publish)
    branch=$3
    if [ -z $SKIP_UPLOAD ]; then
      rsync -ave "ssh " $dist/*.zip $SF_USER@frs.sourceforge.net:$SF_PATH/$tag/
    fi

    git fetch origin +refs/tags/$tag:refs/tags/$tag +refs/heads/$tag.x:refs/remotes/origin/$tag.x
    git switch -C $tag.x origin/$tag.x
    if ! git merge-base --is-ancestor $tag HEAD; then
      echo "Tag $tag is not an ancestor of branch $tag.x"
      exit 1
    fi
    git revert --no-edit $tag
    git push origin $tag.x

    git fetch origin +refs/heads/$branch:refs/remotes/origin/$branch
    git switch -C $branch origin/$branch
    git merge --no-ff $tag.x -m "Release $tag completed"
    if [[ "$branch" =~ ^[0-9]+\.[0-9]+\.x$ && "$tag" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
      build/version.sh advance `get_next_version $tag`
      git commit -am "Advance $branch to `get_property revision`, GeoTools `get_property gt.version`"
    fi
    git push origin $branch
    ;;
esac
