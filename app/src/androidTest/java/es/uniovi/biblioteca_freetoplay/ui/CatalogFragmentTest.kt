package es.uniovi.biblioteca_freetoplay.ui

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import es.uniovi.biblioteca_freetoplay.MainActivity
import es.uniovi.biblioteca_freetoplay.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testNavigationToDetailFragment() {
        // Hacemos una pausa breve para que el ViewModel de Catalogo cargue de DB local o remoto
        Thread.sleep(2000)

        // Verificamos que el RecyclerView está visible
        onView(withId(R.id.recyclerView))
            .check(matches(isDisplayed()))

        // Asegurarnos de que las animaciones o la carga visual terminen
        Thread.sleep(500)

        // Hacemos click en la carátula del primer elemento usando un ViewAction custom
        onView(withId(R.id.recyclerView))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<GameAdapter.GameViewHolder>(
                    0, 
                    clickChildViewWithId(R.id.ivThumbnail)
                )
            )

        // Esperar a que se complete la transacción del Fragment y la animación
        Thread.sleep(1500)

        // Verificamos que el DetailFragment se ha abierto, revisando el FAB de favoritos
        onView(withId(R.id.fabWishlist))
            .check(matches(isDisplayed()))
    }

    private fun clickChildViewWithId(id: Int): androidx.test.espresso.ViewAction {
        return object : androidx.test.espresso.ViewAction {
            override fun getConstraints(): org.hamcrest.Matcher<android.view.View>? = null
            override fun getDescription(): String = "Click on a child view with specified id."
            override fun perform(uiController: androidx.test.espresso.UiController, view: android.view.View) {
                val v = view.findViewById<android.view.View>(id)
                click().perform(uiController, v)
            }
        }
    }
}
