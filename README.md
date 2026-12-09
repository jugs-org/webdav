# ![Logo](src/doc/images/webdav-logo.png) WebDAV Support for JAX-RS

[![Maven Central](https://maven-badges.sml.io/maven-central/org.jugs.webdav/webdav/badge.svg)](https://maven-badges.sml.io/maven-central/org.jugs.webdav/webdav)

## webdav-jaxrs reloaded

This project is a reanimation of [webdav-jaxrs](https://gitlab.com/headcrashing/webdav-jaxrs).

## modules

Since 2.1 some webdav projects and samples received from [Markus Karg](http://www.headcrashing.eu) were reanimated and added as Maven module:

* [webdav-jaxrs](webdav-jaxrs/README.md) (since 2.0)
* [fileserver](fileserver/README.md) (since 2.1)
* [addressbook](addressbook/README.md) (since 2.3)


## features

* WebDAV (RFC 4918) method annotations, headers, properties and preconditions for JAX-RS
* WebDAV SEARCH / DASL ([RFC 5323](https://www.rfc-editor.org/rfc/rfc5323.html)) since 3.5:
  `@SEARCH` annotation, XML model for `DAV:searchrequest`/`DAV:basicsearch` and query schema
  discovery — see [search.adoc](webdav-jaxrs/src/site/asciidoc/search.adoc)

**Note:** `SEARCH` is optional in WebDAV. The library provides the protocol layer only; a server
must implement the `@SEARCH` resource and a search engine explicitly. The [fileserver](fileserver/README.md)
sample contains a small `DAV:basicsearch` engine as a reference implementation.


## More Infos

* Documentation: [webdav-jaxrs](webdav-jaxrs/src/site/README.adoc) with [FAQ](webdav-jaxrs/src/site/asciidoc/faq.adoc)
* WebDAV SEARCH (DASL): [search.adoc](webdav-jaxrs/src/site/asciidoc/search.adoc)
* Release Notes: [CHANGELOG](CHANGELOG.md) (with a look into the [future](src/doc/roadmap.adoc))
* Build and Release Infos: [Releases](src/doc/README.adoc)
* WebDAV Resources: [RFC4918](http://webdav.org/specs/rfc4918.html) and other [resources](http://webdav.org/)

---
Februar 2026,
Oli B.
