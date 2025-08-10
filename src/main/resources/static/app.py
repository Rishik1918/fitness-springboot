# C:\Users\rishi\Desktop\fitness\app.py

from flask import Flask, request, jsonify, render_template, redirect, url_for, session
from flask_cors import CORS
import requests
import os
from auth import auth_blueprint
from plan_generator import plan_blueprint 
from pymongo import MongoClient
from werkzeug.security import generate_password_hash, check_password_hash

app = Flask(__name__)
app.secret_key = os.environ.get('FLASK_SECRET_KEY', 'a_very_secret_key_that_is_not_secure')
CORS(app)

MONGO_URI = "mongodb://localhost:27017/"
client = MongoClient(MONGO_URI)
db = client.fitness_app
users_collection = db.users
user_data_collection = db.user_data

app.register_blueprint(auth_blueprint, url_prefix='/api/auth')
app.register_blueprint(plan_blueprint, url_prefix='/api')

@app.route('/api/login', methods=['POST'])
def login():
    data = request.json
    email = data.get('email')
    password = data.get('password')
    
    user = users_collection.find_one({"email": email})
    if user and check_password_hash(user['password'], password):
        session['logged_in'] = True
        session['user_email'] = user['email']
        session['user_name'] = user['name']
        return jsonify({"success": True, "name": user['name'], "message": "Login successful."}), 200
    else:
        return jsonify({"success": False, "message": "Invalid email or password."}), 401

@app.route('/api/register', methods=['POST'])
def register():
    data = request.json
    name = data.get('name')
    email = data.get('email')
    password = data.get('password')
    
    if users_collection.find_one({"email": email}):
        return jsonify({"success": False, "message": "User with this email already exists."}), 409

    hashed_password = generate_password_hash(password)
    user_data = {
        "name": name,
        "email": email,
        "password": hashed_password
    }
    users_collection.insert_one(user_data)
    
    user_data_collection.insert_one({
        "user_email": email,
        "tracked_data": { "weight": [], "bmi": [] },
        "plan": {}
    })
    
    return jsonify({"success": True, "message": "Account created successfully."}), 201

@app.route('/api/reset-password', methods=['POST'])
def reset_password():
    if not session.get('logged_in'):
        return jsonify({"success": False, "message": "User not logged in"}), 401
    
    data = request.json
    old_password = data.get('old_password')
    new_password = data.get('new_password')
    user_email = session.get('user_email')
    
    user = users_collection.find_one({"email": user_email})
    if user and check_password_hash(user['password'], old_password):
        new_hashed_password = generate_password_hash(new_password)
        users_collection.update_one({"email": user_email}, {"$set": {"password": new_hashed_password}})
        return jsonify({"success": True, "message": "Password updated successfully."}), 200
    else:
        return jsonify({"success": False, "message": "Incorrect old password."}), 401

@app.route('/api/user/data')
def get_user_data():
    if not session.get('logged_in'):
        return jsonify({"success": False, "message": "User not logged in"}), 401

    user_email = session.get('user_email')
    user_data = user_data_collection.find_one({"user_email": user_email})
    
    if user_data:
        user_data.pop('_id', None)
        return jsonify({"success": True, "data": user_data, "user_name": session.get('user_name')}), 200
    
    return jsonify({"success": False, "message": "User data not found."}), 404

@app.route('/login.html')
def login_page():
    if session.get('logged_in'):
        return redirect(url_for('dashboard_page'))
    return render_template('login.html')

@app.route('/logout')
def logout():
    session.clear()
    return redirect(url_for('main_page'))

# New logout route for the back button scenario
@app.route('/api/logout-and-redirect')
def logout_and_redirect():
    session.clear()
    return jsonify({"success": True})

@app.route('/')
def main_page():
    return render_template('index.html')

@app.route('/dashboard.html')
def dashboard_page():
    if not session.get('logged_in'):
        return redirect(url_for('login_page'))
    return render_template('dashboard.html')

@app.route('/program.html')
def program_page():
    if not session.get('logged_in'):
        return redirect(url_for('login_page'))
    return render_template('program.html')

@app.route('/reset_password.html')
def reset_password_page():
    if not session.get('logged_in'):
        return redirect(url_for('login_page'))
    return render_template('reset_password.html')

@app.route('/api/user')
def get_user():
    if session.get('logged_in'):
        return jsonify({"isLoggedIn": True, "name": session.get('user_name')})
    return jsonify({"isLoggedIn": False})

if __name__ == '__main__':
    app.run(host='127.0.0.1', port=5000, debug=True)