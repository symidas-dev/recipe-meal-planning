package hr.algebra.recipemealplanning.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Bundles: every supported language covers the base keys")
class I18nBundleCompletenessTest {

    private static final List<Locale> TRANSLATED = List.of(Locale.forLanguageTag("hr"), Locale.forLanguageTag("es"));

    @Test
    @DisplayName("Croatian and Spanish mirror the base key set and no value is blank")
    void translatedBundlesMirrorTheBase() {
        ResourceBundle base = ResourceBundle.getBundle("messages", Locale.ROOT);

        assertThat(base.keySet()).as("the base bundle must not be empty").isNotEmpty();
        for (Locale locale : TRANSLATED) {
            ResourceBundle translated = ResourceBundle.getBundle("messages", locale);
            assertThat(translated.keySet())
                    .as("keys of %s", locale.toLanguageTag())
                    .isEqualTo(base.keySet());
            for (String key : base.keySet()) {
                assertThat(translated.getString(key))
                        .as("%s in %s", key, locale.toLanguageTag())
                        .isNotBlank();
            }
        }
    }

    @Test
    @DisplayName("Translations differ from the English literals they replaced")
    void translationsAreActuallyTranslated() {
        assertThat(bundle("hr").getString("layout.nav.menu")).isEqualTo("Tjedni jelovnik");
        assertThat(bundle("es").getString("layout.nav.menu")).isEqualTo("Menú semanal");
        assertThat(bundle("hr").getString("menu.board.neededForWeek")).isEqualTo("Potrebno za tjedan");
        assertThat(bundle("es").getString("menu.board.neededForWeek")).isEqualTo("Necesario para la semana");
    }

    @Test
    @DisplayName("Base bundle keeps the English literals the templates used to hardcode")
    void baseBundleKeepsTheEnglishLiterals() {
        ResourceBundle base = ResourceBundle.getBundle("messages", Locale.ROOT);

        assertThat(base.getString("layout.nav.cookbook")).isEqualTo("Cookbook");
        assertThat(base.getString("layout.tagline")).isEqualTo("Recipes, menus, shopping");
        assertThat(base.getString("admin.ingredients.heading")).isEqualTo("Canonical catalog");
        assertThat(base.getString("menu.board.dayTotal")).isEqualTo("Day total");
        assertThat(base.getString("macro.badge.weekTotals")).isEqualTo("Week totals");
        assertThat(base.getString("enum.MealTime.LUNCH")).isEqualTo("Lunch");
    }

    private ResourceBundle bundle(String languageTag) {
        return ResourceBundle.getBundle("messages", Locale.forLanguageTag(languageTag));
    }
}
