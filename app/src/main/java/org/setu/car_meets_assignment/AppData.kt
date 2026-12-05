import android.content.Context
import org.setu.car_meets_assignment.models.CarmeetModel
import org.setu.car_meets_assignment.models.CarmeetStore
import java.io.File

object AppData {

    lateinit var carMeets: CarmeetStore
        private set

    fun initialize(context: Context) {
        val file = File(
            context.filesDir,
            "place_list.json"
        )

        carMeets = CarmeetStore(file)
    }
}
