package com.iqbal.prakkk5

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var storyAdapter: StoryAdapter
    private lateinit var postAdapter: PostAdapter
    private lateinit var recyclerStories: RecyclerView
    private lateinit var recyclerPosts: RecyclerView
    private lateinit var fabAdd: FloatingActionButton

    private val posts = mutableListOf<Post>()
    private var imageUri: Uri? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                imageUri = result.data?.data
                selectedImageView?.setImageURI(imageUri)
            }
        }

    private var selectedImageView: ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerStories = findViewById(R.id.recyclerStories)
        recyclerPosts = findViewById(R.id.recyclerPosts)
        fabAdd = findViewById(R.id.fabAddPost)

        setupStoryRecycler()
        setupPostRecycler()

        fabAdd.setOnClickListener {
            showAddOrEditDialog(isEdit = false)
        }
    }

    private fun setupStoryRecycler() {
        val stories = listOf(
            Story("Man City", R.drawable.logo_manchester_city_4096),
            Story("Man United", R.drawable.manchester_united_logo),
            Story("Barcelona", R.drawable.barca),
            Story("Liverpool", R.drawable.liverpool),
            Story("Man City", R.drawable.logo_manchester_city_4096),
            Story("Liverpool", R.drawable.liverpool),
        )

        storyAdapter = StoryAdapter(stories)
        recyclerStories.apply {
            layoutManager =
                LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = storyAdapter
        }
    }

    private fun setupPostRecycler() {
        posts.addAll(
            listOf(
                Post("Man City", "Manchester Is Blue", ""),
                Post("Man City", "Manchester Is Blue", ""),
                Post("Man City", "Manchester Is Blue", ""),
            )
        )

        postAdapter = PostAdapter(posts,
            onEdit = { pos -> showAddOrEditDialog(isEdit = true, pos) },
            onDelete = { pos ->
                posts.removeAt(pos)
                postAdapter.notifyItemRemoved(pos)
                Toast.makeText(this, "Post dihapus", Toast.LENGTH_SHORT).show()
            })

        recyclerPosts.layoutManager = LinearLayoutManager(this)
        recyclerPosts.adapter = postAdapter
    }

    private fun showAddOrEditDialog(isEdit: Boolean, position: Int? = null) {
        val builder = AlertDialog.Builder(this)
        val view = LayoutInflater.from(this).inflate(R.layout.add_post, null)
        builder.setView(view)

        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etCaption = view.findViewById<EditText>(R.id.etCaption)
        val btnPickImage = view.findViewById<Button>(R.id.btnPickImage)
        val imgPreview = view.findViewById<ImageView>(R.id.imgPreview)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        selectedImageView = imgPreview

        if (isEdit && position != null) {
            val post = posts[position]
            etUsername.setText(post.username)
            etCaption.setText(post.caption)
            if (post.imageUri.isNotEmpty()) {
                imgPreview.setImageURI(Uri.parse(post.imageUri))
            }
        }

        val dialog = builder.create()

        btnPickImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            pickImage.launch(intent)
        }

        btnSave.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty() || imageUri == null) {
                Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isEdit && position != null) {
                posts[position].username = username
                posts[position].caption = caption
                posts[position].imageUri = imageUri.toString()
                postAdapter.notifyItemChanged(position)
                Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                posts.add(Post(username, caption, imageUri.toString()))
                postAdapter.notifyItemInserted(posts.size - 1)
                recyclerPosts.scrollToPosition(posts.size - 1)
                Toast.makeText(this, "Post berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            }

            imageUri = null
            dialog.dismiss()
        }

        dialog.show()
    }
}