package in.havsens.businessmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private val Navy = Color(0xFF17469B)
private val Orange = Color(0xFFF28A28)
private val categories = listOf("CCTV","Solar","RO Service","Electrical","Networking","General Sales")
data class Job(val customer:String,val category:String,val amount:String,val note:String)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
  val prefs=getSharedPreferences("havsens_data",MODE_PRIVATE)
  setContent {
   var records by remember { mutableStateOf(readRecords(prefs)) }
   var customer by remember { mutableStateOf("") }
   var category by remember { mutableStateOf(categories[0]) }
   var amount by remember { mutableStateOf("") }
   var note by remember { mutableStateOf("") }
   var page by remember { mutableStateOf(false) }
   MaterialTheme(colorScheme=lightColorScheme(primary=Navy,secondary=Orange)) {
    Scaffold(topBar={TopAppBar(title={Text("HavSens Business Manager",color=Color.White)},colors=TopAppBarDefaults.topAppBarColors(containerColor=Navy))}) { padding ->
     LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
      item { Text("உங்கள் தொழில் – ஒரே செயலியில்",style=MaterialTheme.typography.titleMedium,color=Navy) }
      item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { FilterChip(selected=!page,onClick={page=false},label={Text("புதிய பதிவு")}); FilterChip(selected=page,onClick={page=true},label={Text("பதிவுகள்")}) } }
      if(!page) {
       item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text("மொத்த வேலைப் பதிவுகள்"); Text(records.size.toString(),style=MaterialTheme.typography.headlineLarge,color=Navy) } } }
       item { OutlinedTextField(customer,{customer=it},label={Text("வாடிக்கையாளர் பெயர்")},modifier=Modifier.fillMaxWidth()) }
       item { Text("தொழில் பிரிவு") }
       item { Column { categories.chunked(2).forEach { group -> Row { group.forEach { c -> FilterChip(selected=category==c,onClick={category=c},label={Text(c)},modifier=Modifier.padding(end=5.dp)) } } } } }
       item { OutlinedTextField(amount,{amount=it},label={Text("தொகை (₹)")},modifier=Modifier.fillMaxWidth()) }
       item { OutlinedTextField(note,{note=it},label={Text("வேலை விவரம்")},modifier=Modifier.fillMaxWidth()) }
       item { Button(onClick={if(customer.isNotBlank()){records=records+Job(customer,category,amount,note);writeRecords(prefs,records);customer="";amount="";note=""}},modifier=Modifier.fillMaxWidth()){Text("பதிவைச் சேமி")} }
      } else {
       if(records.isEmpty()) item { Text("இதுவரை பதிவுகள் இல்லை") }
       items(records.reversed()) { r -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) { Text(r.customer,style=MaterialTheme.typography.titleMedium); Text(r.category); if(r.amount.isNotBlank()) Text("₹"+r.amount); if(r.note.isNotBlank()) Text(r.note) } } }
      }
      item { Text("MVP 1.0.0 • தரவு இந்த மொபைலில் சேமிக்கப்படுகிறது",style=MaterialTheme.typography.labelSmall,color=Color.Gray) }
     }
    }
   }
  }
 }
}
private fun readRecords(p:android.content.SharedPreferences):List<Job> = try { val a=JSONArray(p.getString("records","[]")); (0 until a.length()).map { val o=a.getJSONObject(it); Job(o.getString("customer"),o.getString("category"),o.getString("amount"),o.getString("note")) } } catch(_:Exception){emptyList()}
private fun writeRecords(p:android.content.SharedPreferences,rs:List<Job>){val a=JSONArray();rs.forEach{a.put(JSONObject().put("customer",it.customer).put("category",it.category).put("amount",it.amount).put("note",it.note))};p.edit().putString("records",a.toString()).apply()}
