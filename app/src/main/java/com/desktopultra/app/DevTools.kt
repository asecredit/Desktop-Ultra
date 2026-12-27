package com.desktopultra.app

/** One link in the built-in web-development library. */
data class DevTool(val name: String, val url: String)

/**
 * A curated library of the links a web / WordPress developer needs every day:
 * documentation, WordPress handbooks, CSS frameworks, generators, validators,
 * performance tools, design assets, hosting and learning resources.
 *
 * They are seeded into the bookmark store on first run, so they show up on the
 * new-tab page and in the drawer, and they are browsable / searchable from the
 * "Web dev tools" screen.
 */
object DevTools {

    val categories: List<Pair<String, List<DevTool>>> = listOf(

        "Documentation" to listOf(
            DevTool("MDN Web Docs", "https://developer.mozilla.org"),
            DevTool("W3Schools", "https://www.w3schools.com"),
            DevTool("DevDocs (all APIs offline-ish)", "https://devdocs.io"),
            DevTool("Can I use", "https://caniuse.com"),
            DevTool("web.dev", "https://web.dev"),
            DevTool("CSS-Tricks", "https://css-tricks.com"),
            DevTool("JavaScript.info", "https://javascript.info"),
            DevTool("PHP manual", "https://www.php.net/manual/en/"),
            DevTool("Stack Overflow", "https://stackoverflow.com")
        ),

        "WordPress" to listOf(
            DevTool("Developer Resources", "https://developer.wordpress.org"),
            DevTool("Code Reference", "https://developer.wordpress.org/reference/"),
            DevTool("Theme Handbook", "https://developer.wordpress.org/themes/"),
            DevTool("Plugin Handbook", "https://developer.wordpress.org/plugins/"),
            DevTool("Block Editor Handbook", "https://developer.wordpress.org/block-editor/"),
            DevTool("WP-CLI commands", "https://developer.wordpress.org/cli/commands/"),
            DevTool("WordPress Trac", "https://core.trac.wordpress.org"),
            DevTool("WP Stack Exchange", "https://wordpress.stackexchange.com"),
            DevTool("Elementor Developers", "https://developers.elementor.com"),
            DevTool("WooCommerce Docs", "https://woocommerce.com/documentation/"),
            DevTool("ACF Documentation", "https://www.advancedcustomfields.com/resources/"),
            DevTool("Make WordPress", "https://make.wordpress.org")
        ),

        "Frameworks & CSS" to listOf(
            DevTool("Bootstrap", "https://getbootstrap.com"),
            DevTool("Tailwind CSS", "https://tailwindcss.com"),
            DevTool("React", "https://react.dev"),
            DevTool("Vue.js", "https://vuejs.org"),
            DevTool("Alpine.js", "https://alpinejs.dev"),
            DevTool("GSAP", "https://gsap.com"),
            DevTool("Swiper", "https://swiperjs.com"),
            DevTool("Google Fonts", "https://fonts.google.com"),
            DevTool("Font Awesome", "https://fontawesome.com"),
            DevTool("Heroicons", "https://heroicons.com"),
            DevTool("Lucide icons", "https://lucide.dev")
        ),

        "Code playgrounds" to listOf(
            DevTool("CodePen", "https://codepen.io"),
            DevTool("JSFiddle", "https://jsfiddle.net"),
            DevTool("CodeSandbox", "https://codesandbox.io"),
            DevTool("StackBlitz", "https://stackblitz.com"),
            DevTool("JSBin", "https://jsbin.com"),
            DevTool("CSS Battle", "https://cssbattle.dev")
        ),

        "Converters & helpers" to listOf(
            DevTool("Regex101", "https://regex101.com"),
            DevTool("JSONLint", "https://jsonlint.com"),
            DevTool("JSON to CSV", "https://www.convertcsv.com/json-to-csv.htm"),
            DevTool("JWT.io", "https://jwt.io"),
            DevTool("Base64 encode/decode", "https://www.base64decode.org"),
            DevTool("URL encoder", "https://www.urlencoder.org"),
            DevTool("Crontab guru", "https://crontab.guru"),
            DevTool("Diff checker", "https://www.diffchecker.com"),
            DevTool("SQL formatter", "https://sqlformat.org"),
            DevTool("HTML formatter", "https://htmlformatter.com"),
            DevTool("Htaccess tester", "https://htaccess.madewithlove.com"),
            DevTool("UUID generator", "https://www.uuidgenerator.net"),
            DevTool("Lorem ipsum", "https://www.lipsum.com")
        ),

        "Performance & SEO" to listOf(
            DevTool("PageSpeed Insights", "https://pagespeed.web.dev"),
            DevTool("Lighthouse docs", "https://developer.chrome.com/docs/lighthouse/overview/"),
            DevTool("GTmetrix", "https://gtmetrix.com"),
            DevTool("WebPageTest", "https://www.webpagetest.org"),
            DevTool("Schema validator", "https://validator.schema.org"),
            DevTool("Rich results test", "https://search.google.com/test/rich-results"),
            DevTool("Search Console", "https://search.google.com/search-console"),
            DevTool("Bing Webmaster", "https://www.bing.com/webmasters"),
            DevTool("W3C HTML validator", "https://validator.w3.org"),
            DevTool("Google Analytics", "https://analytics.google.com")
        ),

        "Design & assets" to listOf(
            DevTool("Figma", "https://www.figma.com"),
            DevTool("Dribbble", "https://dribbble.com"),
            DevTool("Behance", "https://www.behance.net"),
            DevTool("Unsplash", "https://unsplash.com"),
            DevTool("Pexels", "https://www.pexels.com"),
            DevTool("TinyPNG", "https://tinypng.com"),
            DevTool("Squoosh", "https://squoosh.app"),
            DevTool("SVGOMG", "https://jakearchibald.github.io/svgomg/"),
            DevTool("Coolors palette", "https://coolors.co"),
            DevTool("Google Material icons", "https://fonts.google.com/icons"),
            DevTool("Favicon generator", "https://realfavicongenerator.net")
        ),

        "Hosting & DevOps" to listOf(
            DevTool("GitHub", "https://github.com"),
            DevTool("GitHub Actions docs", "https://docs.github.com/actions"),
            DevTool("Vercel", "https://vercel.com"),
            DevTool("Netlify", "https://www.netlify.com"),
            DevTool("Cloudflare dashboard", "https://dash.cloudflare.com"),
            DevTool("Let's Encrypt", "https://letsencrypt.org"),
            DevTool("DigitalOcean", "https://www.digitalocean.com"),
            DevTool("cPanel", "https://cpanel.net"),
            DevTool("SSL Labs test", "https://www.ssllabs.com/ssltest/"),
            DevTool("Whats my DNS", "https://www.whatsmydns.net"),
            DevTool("MXToolbox", "https://mxtoolbox.com")
        ),

        "Learning" to listOf(
            DevTool("freeCodeCamp", "https://www.freecodecamp.org"),
            DevTool("roadmap.sh", "https://roadmap.sh"),
            DevTool("Frontend Mentor", "https://www.frontendmentor.io"),
            DevTool("web.dev learn", "https://web.dev/learn"),
            DevTool("WordPress TV", "https://wordpress.tv"),
            DevTool("Smashing Magazine", "https://www.smashingmagazine.com")
        )
    )

    fun all(): List<DevTool> = categories.flatMap { it.second }

    fun count(): Int = all().size

    /** Adds every link to the bookmarks (idempotent). */
    fun seedBookmarks() {
        all().forEach { BookmarkStore.add(Bookmark(it.name, it.url)) }
    }
}
