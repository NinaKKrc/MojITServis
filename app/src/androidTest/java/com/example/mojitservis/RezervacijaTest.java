package com.example.mojitservis;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.DatePicker;
import android.widget.TimePicker;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Matcher;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Calendar;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class RezervacijaTest {
    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test
    public void vseTriNapraveOdprejoPravilenObrazec() {
        int[] slike = {R.id.slikaRacunalnik, R.id.slikaTelefon, R.id.slikaTiskalnik};
        int[] imena = {R.string.racunalnik, R.string.telefon, R.string.tiskalnik};
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            for (int i = 0; i < slike.length; i++) {
                onView(withId(slike[i])).perform(scrollTo(), click());
                onView(withId(R.id.naslovRezervacije)).check(matches(withText(
                        context.getString(R.string.naslov_rezervacije, context.getString(imena[i])))));
                pressBack();
            }
        }
    }

    @Test
    public void praznaPoljaInNapacnaEpostaNeOdprejoPotrditve() {
        try (ActivityScenario<RezervacijaActivity> scenario = odpriObrazec()) {
            onView(withId(R.id.gumbPotrdi)).perform(scrollTo(), click());
            onView(withId(R.id.vnosIme)).check(matches(hasErrorText(context.getString(R.string.obvezno_polje))));
            onView(withText(R.string.potrditev_naslov)).check(doesNotExist());
            izpolniPolja("napacen-naslov");
            onView(withId(R.id.gumbPotrdi)).perform(scrollTo(), click());
            onView(withId(R.id.vnosEposta)).check(matches(hasErrorText(context.getString(R.string.napacna_eposta))));
            onView(withText(R.string.potrditev_naslov)).check(doesNotExist());
        }
    }

    @Test
    public void rezervacijaOhraniPodatkePoPreklicuInPonovniIzdelaviZaslona() {
        try (ActivityScenario<RezervacijaActivity> scenario = odpriObrazec()) {
            izpolniPolja("ana@example.si");
            onView(withId(R.id.izbiraPosega)).perform(scrollTo(), click());
            onData(equalTo("Popravilo")).perform(click());
            onView(withId(R.id.gumbDatum)).perform(scrollTo(), click());
            onView(isAssignableFrom(DatePicker.class)).perform(new ViewAction() {
                @Override public Matcher<View> getConstraints() { return isAssignableFrom(DatePicker.class); }
                @Override public String getDescription() { return "Izberi jutrišnji datum"; }
                @Override public void perform(UiController uiController, View view) {
                    Calendar jutri = Calendar.getInstance();
                    jutri.add(Calendar.DAY_OF_MONTH, 1);
                    Calendar danes = Calendar.getInstance();
                    danes.set(Calendar.HOUR_OF_DAY, 0);
                    danes.set(Calendar.MINUTE, 0);
                    danes.set(Calendar.SECOND, 0);
                    danes.set(Calendar.MILLISECOND, 0);
                    assertTrue(((DatePicker) view).getMinDate() >= danes.getTimeInMillis());
                    ((DatePicker) view).updateDate(jutri.get(Calendar.YEAR),
                            jutri.get(Calendar.MONTH), jutri.get(Calendar.DAY_OF_MONTH));
                }
            });
            onView(withId(android.R.id.button1)).perform(click());
            onView(withId(R.id.gumbUra)).perform(scrollTo(), click());
            onView(isAssignableFrom(TimePicker.class)).perform(new ViewAction() {
                @Override public Matcher<View> getConstraints() { return isAssignableFrom(TimePicker.class); }
                @Override public String getDescription() { return "Izberi 14:30"; }
                @Override public void perform(UiController uiController, View view) {
                    ((TimePicker) view).setHour(14);
                    ((TimePicker) view).setMinute(30);
                }
            });
            onView(withId(android.R.id.button1)).perform(click());
            onView(withId(R.id.kontaktSms)).perform(scrollTo(), click());
            onView(withId(R.id.kontaktKlic)).perform(scrollTo(), click());
            onView(withId(R.id.kontaktSms)).check(matches(isNotChecked()));
            scenario.recreate();
            onView(withId(R.id.vnosIme)).check(matches(withText("Ana Novak")));
            onView(withId(R.id.vnosOpis)).check(matches(withText("Naprava se ne vklopi.")));
            onView(withId(R.id.kontaktKlic)).check(matches(isChecked()));
            onView(withId(R.id.gumbPotrdi)).perform(scrollTo(), click());
            onView(withId(android.R.id.message)).check(matches(withText(allOf(
                    containsString("Telefon"), containsString("Popravilo"), containsString("Ana Novak"),
                    containsString("14:30"), containsString(context.getString(R.string.klic))))));
            onView(withText(R.string.preklici)).perform(click());
            onView(withId(R.id.vnosEposta)).check(matches(withText("ana@example.si")));
            onView(withId(R.id.gumbPotrdi)).perform(scrollTo(), click());
            onView(withText(R.string.potrdi)).perform(click());
            onView(withText(R.string.potrditev_naslov)).check(doesNotExist());
        }
    }

    private ActivityScenario<RezervacijaActivity> odpriObrazec() {
        Intent intent = new Intent(context, RezervacijaActivity.class);
        intent.putExtra("naprava", context.getString(R.string.telefon));
        return ActivityScenario.launch(intent);
    }

    private void izpolniPolja(String eposta) {
        onView(withId(R.id.vnosIme)).perform(scrollTo(), replaceText("Ana Novak"), closeSoftKeyboard());
        onView(withId(R.id.vnosEposta)).perform(scrollTo(), replaceText(eposta), closeSoftKeyboard());
        onView(withId(R.id.vnosTelefon)).perform(scrollTo(), replaceText("031 555 123"), closeSoftKeyboard());
        onView(withId(R.id.vnosOpis)).perform(scrollTo(), replaceText("Naprava se ne vklopi."), closeSoftKeyboard());
    }
}
