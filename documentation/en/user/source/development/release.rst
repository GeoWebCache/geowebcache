.. _release:

Release Guide
=============

GeoWebCache is released in step with GeoTools and GeoServer. A GeoWebCache release is built against a GeoTools release, deployed to the maven repository so the GeoServer release can be built with it, and published to SourceForge once GeoServer has been released successfully.

Versions follow the pattern ``2.1.0-SNAPSHOT`` → ``2.1.0`` → ``2.1.1-SNAPSHOT``:

* ``main`` is the next series, for example ``2.2.0-SNAPSHOT`` with GeoTools ``37.0-SNAPSHOT``.
* The stable branch is the next patch release, for example ``2.1.x`` at ``2.1.1-SNAPSHOT`` with GeoTools ``36.1-SNAPSHOT``.

The scripts in the ``build`` folder are used for each step:

* ``build/version.sh`` shows and updates the GeoWebCache and GeoTools versions.
* ``build/release.sh`` drafts release notes, builds, deploys and publishes a release.

Run either script without arguments for a usage summary.

Requirements
------------

* Commit access to the `GeoWebCache repository <https://github.com/GeoWebCache/geowebcache>`__.
* Credentials for `repo.osgeo.org <https://repo.osgeo.org>`__ with permission to deploy to the GeoServer repositories, added to :file:`~/.m2/settings.xml` as the ``nexus`` server.
* A SourceForge account with access to the GeoWebCache project, and an SSH key set up for :command:`rsync`.
* Java 17, Maven, Git, make and Sphinx.

They can also be run from a local checkout, where ``origin`` is the official GeoWebCache repository.
These steps are eventually intended for Jenkins release jobs, and make use the following environment variables:

* ``MAVEN_FLAGS``  
  Flags used in calls to :command:`mvn`, such as ``-s settings.xml --batch-mode``.

* ``GIT_USER``, ``GIT_EMAIL``  
  Git identity used for release commits.

* ``SF_USER``
  SourceForge username used by ``publish``.

* ``SKIP_TESTS``, ``SKIP_TAG``, ``SKIP_UPLOAD``
  Skip tests during ``build``, pushing the tag and release branch during ``build``, or uploading to SourceForge during ``publish``.



Check the versions
------------------

From a checkout of the branch being released:

.. code-block:: bash

   build/version.sh

.. code-block:: text

   geowebcache: 2.1.1-SNAPSHOT
   geotools: 36.1-SNAPSHOT

Update the release notes
------------------------

The build checks that :file:`RELEASE_NOTES.md` has a heading for the release, so update the release notes first.

#. Print a draft section listing the commits since the previous release:

   .. code-block:: bash

      build/release.sh notes 2.1.1 36.1

   The GeoTools release is optional, defaulting to ``gt.version`` from :file:`geowebcache/pom.xml`.

   .. code-block:: markdown

      ## GeoWebCache 2.1.1 (2026-12-15)

      Maintenance release of the 2.1.x series, built against GeoTools 36.1.

      ### Improvements

      - ...

      ### Fixes

      - ...

#. Add the section to the top of :file:`RELEASE_NOTES.md`, below the title, and edit it to describe the release. Remove internal changes and combine related commits.

#. Commit the release notes to the branch being released, using a pull request if you prefer a review:

   .. code-block:: bash

      git commit -am "Release notes for 2.1.1"
      git push origin 2.1.x

Build the release
-----------------

Build the release from the branch, using the GeoTools release it depends on:

.. code-block:: bash

   build/release.sh build 2.1.1 2.1.x 36.1

The build:

#. Creates the release branch ``2.1.1.x`` from ``origin/2.1.x``.
#. Checks :file:`RELEASE_NOTES.md` has a heading for ``2.1.1``.
#. Sets the version to ``2.1.1`` and GeoTools to ``36.1``, refusing a GeoTools snapshot.
#. Builds the documentation, runs the maven build with tests, and assembles the release artifacts into :file:`distribution/2.1.1`.
#. Commits ``Release 2.1.1``, tags it ``2.1.1``, and pushes the tag and release branch.

Use ``SKIP_TESTS=true`` to skip tests, or ``SKIP_TAG=true`` to keep the tag and release branch local while trying out a build.

Deploy to the maven repository
------------------------------

Deploy the release so downstream projects can build against it:

.. code-block:: bash

   build/release.sh deploy 2.1.1

The GeoServer release can now be built with GeoWebCache ``2.1.1``. Wait for the GeoServer release to be built and tested before publishing.

Publish the release
-------------------

Once GeoServer has been released successfully, publish the release:

.. code-block:: bash

   export SF_USER=<sourceforge user>
   build/release.sh publish 2.1.1 2.1.x

The publish:

#. Uploads the artifacts in :file:`distribution/2.1.1` to SourceForge.
#. Reverts the release commit on ``2.1.1.x`` and merges it back into ``2.1.x``.
#. Advances a stable branch to the next patch version, here ``2.1.2-SNAPSHOT`` with GeoTools ``36.2-SNAPSHOT``.
#. Pushes ``2.1.x``.

The ``main`` branch is not advanced; see the next section after the first release of a series.

Finally, `create a GitHub release <https://github.com/GeoWebCache/geowebcache/tags>`__ for the tag, using the release notes section as the description.

Create the stable branch
------------------------

The first release of a series (here ``2.1.0``) is built, deployed and published from ``main``, using ``main`` as the branch. Once published, create the stable branch and move ``main`` to the next series.

#. Create the ``2.1.x`` branch and advance it to the next patch version:

   .. code-block:: bash

      git fetch origin
      git switch --no-track -c 2.1.x origin/main
      build/version.sh advance
      git commit -am "Advance 2.1.x to 2.1.1-SNAPSHOT, GeoTools 36.1-SNAPSHOT"
      git push origin 2.1.x

   The ``advance`` command moves GeoWebCache from ``2.1.0`` to ``2.1.1`` and GeoTools from ``36.0`` to ``36.1``.

#. Move ``main`` to the next series:

   .. code-block:: bash

      git switch main
      git pull origin main
      build/version.sh rename 2.2.0 37.0
      git commit -am "Update version to 2.2.0-SNAPSHOT, GeoTools 37.0-SNAPSHOT"
      git push origin main

#. In Jenkins, archive the old maintenance jobs and copy the stable jobs for the new branch, as is done for GeoTools and GeoServer.

Release candidates and milestones, such as ``2.2-RC``, are built from ``main`` in the same way and do not create a stable branch.

Tips:

* The next versions can also be given explicitly, such as ``build/version.sh advance 2.1.2 36.2``.
* The GeoTools version can be changed on its own, such as ``build/version.sh gt 36.2``.
