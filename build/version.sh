#!/bin/bash

# error out if any statements fail
set -e

function usage() {
  echo "$0 [info]"
  echo "$0 advance [<release> [<gt.release>]]"
  echo "$0 rename <release> <gt.release>"
  echo "$0 gt <gt.release>"
  echo
  echo "Updates version references in the git checkout of the current directory,"
  echo "current versions are read from geowebcache/pom.xml."
  echo
  echo " info    : List GeoWebCache and GeoTools versions (default)"
  echo " advance : Stable branch to next patch version, including x.y GeoTools"
  echo " rename  : Main branch to next series, including GeoTools"
  echo " gt      : GeoTools version only"
  echo
  echo "Examples:"
  echo " $0 advance           (2.1.0 -> 2.1.1, GeoTools 36.0 -> 36.1)"
  echo " $0 advance 2.1.2 36.2"
  echo " $0 rename 2.2.0 37.0"
  echo " $0 gt 36.2"
}

command=${1:-info}

case "$command:$#" in
  info:0|info:1|advance:1|advance:2|advance:3|rename:3|gt:2) ;;
  *) usage; exit 1 ;;
esac

cd `git rev-parse --show-toplevel`
. build/functions

if [ "$command" == "info" ]; then
  echo "geowebcache: `get_property revision`"
  echo "geotools: `get_property gt.version`"
  exit 0
fi

current=`get_property revision`
current=${current%-SNAPSHOT}
gt_current=`get_property gt.version`
gt_current=${gt_current%-SNAPSHOT}

case "$command" in
  advance)
    release=$2
    gt_release=$3
    if [ -z $release ]; then
      if [[ ! "$current" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
        echo "Current version $current is not x.y.z, specify the release"
        exit 1
      fi
      release=`get_next_version $current`
    fi
    if [ -z $gt_release ] && [[ "$gt_current" =~ ^[0-9]+\.[0-9]+$ ]]; then
      gt_release=`get_next_version $gt_current`
    fi
    ;;
  rename)
    release=$2
    gt_release=$3
    ;;
  gt)
    gt_release=$2
    ;;
esac

if [ ! -z $release ]; then
  echo "updating $current-SNAPSHOT to $release-SNAPSHOT"
  set_property revision $release-SNAPSHOT
fi
if [ ! -z $gt_release ]; then
  echo "updating GeoTools $gt_current-SNAPSHOT to $gt_release-SNAPSHOT"
  set_property gt.version $gt_release-SNAPSHOT
fi
